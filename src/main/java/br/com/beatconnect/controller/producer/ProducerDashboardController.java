package br.com.beatconnect.controller.producer;

import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.BeatService;
import br.com.beatconnect.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/producer")
public class ProducerDashboardController {
    private final DashboardService dashboards;
    private final BeatService beats;

    public ProducerDashboardController(DashboardService dashboards, BeatService beats) {
        this.dashboards = dashboards;
        this.beats = beats;
    }

    @GetMapping
    public String dashboard(@RequestParam(defaultValue = "") String q,
                            @RequestParam(defaultValue = "0") int page,
                            @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("dashboard", dashboards.producer(principal.id()));
        model.addAttribute("beats", beats.producerBeats(principal.id(), q, page, principal.id()));
        model.addAttribute("q", q);
        return "producer/dashboard";
    }
}
