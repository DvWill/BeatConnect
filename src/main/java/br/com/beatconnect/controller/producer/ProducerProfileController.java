package br.com.beatconnect.controller.producer;

import br.com.beatconnect.dto.ProfileForm;
import br.com.beatconnect.exception.DuplicateResourceException;
import br.com.beatconnect.exception.StorageException;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/producer/profile")
public class ProducerProfileController {
    private final UserService users;

    public ProducerProfileController(UserService users) { this.users = users; }

    @GetMapping("/edit")
    public String form(@AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        var user = users.get(principal.id());
        if (!model.containsAttribute("profileForm")) model.addAttribute("profileForm", users.toProfileForm(user));
        model.addAttribute("user", user);
        return "producer/profile-form";
    }

    @PostMapping("/edit")
    public String update(@Valid @ModelAttribute ProfileForm profileForm, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                         RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                users.updateProfile(principal.id(), profileForm);
                redirect.addFlashAttribute("success", "Perfil atualizado. Entre novamente se você alterou o usuário ou e-mail.");
                return "redirect:/producer";
            } catch (DuplicateResourceException | StorageException exception) {
                binding.reject("profile", exception.getMessage());
            }
        }
        model.addAttribute("user", users.get(principal.id()));
        return "producer/profile-form";
    }
}
