package br.com.beatconnect.controller.admin;

import br.com.beatconnect.dto.BeatFilter;
import br.com.beatconnect.dto.BeatForm;
import br.com.beatconnect.exception.StorageException;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.BeatService;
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
@RequestMapping("/admin/beats")
public class AdminBeatController {
    private final BeatService beats;
    private final UserService users;

    public AdminBeatController(BeatService beats, UserService users) {
        this.beats = beats;
        this.users = users;
    }

    @GetMapping
    public String list(@ModelAttribute("filter") BeatFilter filter, @RequestParam(defaultValue = "0") int page,
                       @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("beats", beats.search(filter, page, principal.id()));
        return "admin/beats";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("beatForm", new BeatForm());
        formOptions(model, false);
        return "admin/beat-form";
    }

    @PostMapping
    public String create(@RequestParam UUID producerId, @Valid @ModelAttribute BeatForm beatForm,
                         BindingResult binding, Model model, RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                beats.create(beatForm, producerId);
                redirect.addFlashAttribute("success", "Beat cadastrado pelo administrador.");
                return "redirect:/admin/beats";
            } catch (IllegalArgumentException | StorageException exception) {
                binding.reject("beat", exception.getMessage());
            }
        }
        model.addAttribute("producerId", producerId);
        formOptions(model, false);
        return "admin/beat-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        var beat = beats.getOwned(id, principal.id(), principal.role());
        model.addAttribute("beat", beat);
        model.addAttribute("beatForm", beats.toForm(beat));
        model.addAttribute("producerId", beat.getProducer().getId());
        formOptions(model, true);
        return "admin/beat-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute BeatForm beatForm, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                         RedirectAttributes redirect) {
        var beat = beats.getOwned(id, principal.id(), principal.role());
        if (!binding.hasErrors()) {
            try {
                beats.update(id, beatForm, principal.id(), principal.role());
                redirect.addFlashAttribute("success", "Beat atualizado.");
                return "redirect:/admin/beats";
            } catch (StorageException exception) {
                binding.reject("beat", exception.getMessage());
            }
        }
        model.addAttribute("beat", beat);
        model.addAttribute("producerId", beat.getProducer().getId());
        formOptions(model, true);
        return "admin/beat-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirect) {
        beats.delete(id, principal.id(), principal.role());
        redirect.addFlashAttribute("success", "Beat excluído.");
        return "redirect:/admin/beats";
    }

    private void formOptions(Model model, boolean editing) {
        model.addAttribute("producers", users.allProducers());
        model.addAttribute("editing", editing);
    }
}
