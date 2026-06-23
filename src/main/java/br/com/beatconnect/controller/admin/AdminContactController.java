package br.com.beatconnect.controller.admin;

import br.com.beatconnect.dto.ContactForm;
import br.com.beatconnect.model.ContactStatus;
import br.com.beatconnect.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/admin/messages")
public class AdminContactController {
    private final ContactService contacts;
    public AdminContactController(ContactService contacts) { this.contacts = contacts; }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("messages", contacts.search(q, page));
        model.addAttribute("q", q);
        return "admin/messages";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("contactForm", new ContactForm());
        return "admin/message-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute ContactForm contactForm, BindingResult binding,
                         RedirectAttributes redirect) {
        if (binding.hasErrors()) return "admin/message-form";
        contacts.create(contactForm);
        redirect.addFlashAttribute("success", "Mensagem cadastrada.");
        return "redirect:/admin/messages";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable UUID id, Model model) {
        model.addAttribute("message", contacts.get(id));
        return "admin/message-details";
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable UUID id, @RequestParam ContactStatus status,
                         RedirectAttributes redirect) {
        contacts.updateStatus(id, status);
        redirect.addFlashAttribute("success", "Status atualizado.");
        return "redirect:/admin/messages/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, RedirectAttributes redirect) {
        contacts.delete(id);
        redirect.addFlashAttribute("success", "Mensagem excluída.");
        return "redirect:/admin/messages";
    }
}
