package br.com.beatconnect.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class RateLimitFilter extends OncePerRequestFilter {
    private static final int LIMIT = 20;
    private static final long WINDOW_SECONDS = 15 * 60;
    private final Map<String, Window> attempts = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("POST".equals(request.getMethod()) && isSensitive(request.getRequestURI())) {
            String key = request.getRemoteAddr() + ':' + request.getRequestURI();
            long now = Instant.now().getEpochSecond();
            Window window = attempts.compute(key, (ignored, current) ->
                    current == null || now - current.startedAt > WINDOW_SECONDS
                            ? new Window(now, 1) : new Window(current.startedAt, current.count + 1));
            if (window.count > LIMIT) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("text/plain;charset=UTF-8");
                response.getWriter().write("Muitas tentativas. Aguarde alguns minutos e tente novamente.");
                return;
            }
            if (attempts.size() > 10_000) attempts.entrySet().removeIf(e -> now - e.getValue().startedAt > WINDOW_SECONDS);
        }
        chain.doFilter(request, response);
    }

    private boolean isSensitive(String path) {
        return path.equals("/login") || path.equals("/cadastro") || path.equals("/contato");
    }

    private record Window(long startedAt, int count) { }
}
