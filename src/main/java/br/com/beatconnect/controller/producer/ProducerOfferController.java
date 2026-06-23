package br.com.beatconnect.controller.producer;

import br.com.beatconnect.dto.ServiceForm;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.OfferService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/producer/services")
public class ProducerOfferController {
    private final OfferService offers;

    public ProducerOfferController(OfferService offers) { this.offers = offers; }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page,
                       @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("offers", offers.producerOffers(principal.id(), q, page));
        model.addAttribute("q", q);
        return "producer/services";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("serviceForm", new ServiceForm());
        model.addAttribute("editing", false);
        return "producer/service-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute ServiceForm serviceForm, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                         RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("editing", false);
            return "producer/service-form";
        }
        offers.create(serviceForm, principal.id());
        redirect.addFlashAttribute("success", "Serviço publicado.");
        return "redirect:/producer/services";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        var offer = offers.getOwned(id, principal.id(), principal.role());
        model.addAttribute("offer", offer);
        model.addAttribute("serviceForm", offers.toForm(offer));
        model.addAttribute("editing", true);
        return "producer/service-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute ServiceForm serviceForm, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                         RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("offer", offers.getOwned(id, principal.id(), principal.role()));
            model.addAttribute("editing", true);
            return "producer/service-form";
        }
        offers.update(id, serviceForm, principal.id(), principal.role());
        redirect.addFlashAttribute("success", "Serviço atualizado.");
        return "redirect:/producer/services";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirect) {
        offers.delete(id, principal.id(), principal.role());
        redirect.addFlashAttribute("success", "Serviço excluído.");
        return "redirect:/producer/services";
    }
}
