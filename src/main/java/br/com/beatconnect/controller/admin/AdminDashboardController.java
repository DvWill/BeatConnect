package br.com.beatconnect.controller.admin;

import br.com.beatconnect.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final DashboardService dashboards;

    public AdminDashboardController(DashboardService dashboards) { this.dashboards = dashboards; }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("dashboard", dashboards.admin());
        return "admin/dashboard";
    }
}
