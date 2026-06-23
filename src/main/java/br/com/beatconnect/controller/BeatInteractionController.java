package br.com.beatconnect.controller;

import br.com.beatconnect.dto.CommentForm;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.BeatService;
import br.com.beatconnect.service.InteractionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/beats")
public class BeatInteractionController {
    private final BeatService beats;
    private final InteractionService interactions;

    public BeatInteractionController(BeatService beats, InteractionService interactions) {
        this.beats = beats;
        this.interactions = interactions;
    }

    @GetMapping("/{id}")
    public String details(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("details", beats.details(id, principal == null ? null : principal.id()));
        model.addAttribute("commentForm", new CommentForm());
        return "public/beat-details";
    }

    @PostMapping("/{id}/like")
    public String like(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                       @RequestParam(required = false) String returnTo, RedirectAttributes redirect) {
        boolean created = interactions.like(id, principal.id());
        if (!created) redirect.addFlashAttribute("info", "Você já curtiu este beat.");
        return redirectAfterInteraction(id, returnTo);
    }

    @PostMapping("/{id}/unlike")
    public String unlike(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                         @RequestParam(required = false) String returnTo) {
        interactions.unlike(id, principal.id());
        return redirectAfterInteraction(id, returnTo);
    }

    @PostMapping("/{id}/comments")
    public String comment(@PathVariable UUID id, @Valid @ModelAttribute CommentForm commentForm,
                          BindingResult binding, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        if (binding.hasErrors()) {
            model.addAttribute("details", beats.details(id, principal.id()));
            return "public/beat-details";
        }
        interactions.comment(id, principal.id(), commentForm);
        return "redirect:/beats/" + id + "#comments";
    }

    @PostMapping("/{beatId}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable UUID beatId, @PathVariable UUID commentId,
                                @AuthenticationPrincipal AppUserPrincipal principal) {
        interactions.deleteComment(commentId, principal.id(), principal.role());
        return "redirect:/beats/" + beatId + "#comments";
    }

    private String redirectAfterInteraction(UUID beatId, String returnTo) {
        return "feed".equals(returnTo) ? "redirect:/feed" : "redirect:/beats/" + beatId;
    }
}
