package br.com.beatconnect.controller.admin;

import br.com.beatconnect.dto.AdminUserForm;
import br.com.beatconnect.exception.DuplicateResourceException;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserService users;
    public AdminUserController(UserService users) { this.users = users; }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("users", users.search(q, page));
        model.addAttribute("q", q);
        return "admin/users";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("userForm", new AdminUserForm());
        model.addAttribute("editing", false);
        return "admin/user-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("userForm") AdminUserForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                users.createByAdmin(form);
                redirect.addFlashAttribute("success", "Usuário cadastrado.");
                return "redirect:/admin/users";
            } catch (DuplicateResourceException | IllegalArgumentException exception) {
                binding.reject("user", exception.getMessage());
            }
        }
        model.addAttribute("editing", false);
        return "admin/user-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {
        var user = users.get(id);
        model.addAttribute("user", user);
        model.addAttribute("userForm", users.toAdminForm(user));
        model.addAttribute("editing", true);
        return "admin/user-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute("userForm") AdminUserForm form,
                         BindingResult binding, Model model, RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                users.updateByAdmin(id, form);
                redirect.addFlashAttribute("success", "Usuário atualizado.");
                return "redirect:/admin/users";
            } catch (DuplicateResourceException | IllegalArgumentException exception) {
                binding.reject("user", exception.getMessage());
            }
        }
        model.addAttribute("user", users.get(id));
        model.addAttribute("editing", true);
        return "admin/user-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirect) {
        users.deleteByAdmin(id, principal.id());
        redirect.addFlashAttribute("success", "Usuário excluído.");
        return "redirect:/admin/users";
    }
}
