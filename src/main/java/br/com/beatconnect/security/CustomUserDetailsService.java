package br.com.beatconnect.security;

import br.com.beatconnect.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public CustomUserDetailsService(UserRepository users) { this.users = users; }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        return users.findByEmailIgnoreCaseOrUsernameIgnoreCase(login, login)
                .map(AppUserPrincipal::from)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));
    }
}
