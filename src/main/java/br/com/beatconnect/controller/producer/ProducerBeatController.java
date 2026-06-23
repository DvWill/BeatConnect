package br.com.beatconnect.controller.producer;

import br.com.beatconnect.dto.BeatForm;
import br.com.beatconnect.exception.StorageException;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.BeatService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/producer/beats")
public class ProducerBeatController {
    private final BeatService beats;

    public ProducerBeatController(BeatService beats) { this.beats = beats; }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("beatForm", new BeatForm());
        model.addAttribute("editing", false);
        return "producer/beat-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute BeatForm beatForm, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                         RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                beats.create(beatForm, principal.id());
                redirect.addFlashAttribute("success", "Beat publicado. Agora é só dar play.");
                return "redirect:/producer";
            } catch (IllegalArgumentException | StorageException exception) {
                binding.reject("upload", exception.getMessage());
            }
        }
        model.addAttribute("editing", false);
        return "producer/beat-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        var beat = beats.getOwned(id, principal.id(), principal.role());
        model.addAttribute("beat", beat);
        model.addAttribute("beatForm", beats.toForm(beat));
        model.addAttribute("editing", true);
        return "producer/beat-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute BeatForm beatForm, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                         RedirectAttributes redirect) {
        var beat = beats.getOwned(id, principal.id(), principal.role());
        if (!binding.hasErrors()) {
            try {
                beats.update(id, beatForm, principal.id(), principal.role());
                redirect.addFlashAttribute("success", "Beat atualizado com sucesso.");
                return "redirect:/producer";
            } catch (StorageException exception) {
                binding.reject("upload", exception.getMessage());
            }
        }
        model.addAttribute("beat", beat);
        model.addAttribute("editing", true);
        return "producer/beat-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirect) {
        beats.delete(id, principal.id(), principal.role());
        redirect.addFlashAttribute("success", "Beat excluído.");
        return "redirect:/producer";
    }
}
