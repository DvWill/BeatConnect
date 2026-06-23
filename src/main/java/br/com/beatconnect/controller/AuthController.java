package br.com.beatconnect.controller;

import br.com.beatconnect.dto.RegisterForm;
import br.com.beatconnect.exception.DuplicateResourceException;
import br.com.beatconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) { this.userService = userService; }

    @GetMapping("/cadastro")
    public String registerForm(Model model) {
        if (!model.containsAttribute("registerForm")) model.addAttribute("registerForm", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/cadastro")
    public String register(@Valid @ModelAttribute RegisterForm registerForm, BindingResult binding,
                           RedirectAttributes redirect) {
        if (binding.hasErrors()) return "auth/register";
        try {
            userService.register(registerForm);
        } catch (DuplicateResourceException exception) {
            binding.reject("duplicate", exception.getMessage());
            return "auth/register";
        }
        redirect.addFlashAttribute("success", "Conta criada! Entre para publicar seu primeiro beat.");
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() { return "auth/login"; }
}
