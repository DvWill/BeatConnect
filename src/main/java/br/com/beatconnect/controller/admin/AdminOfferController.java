package br.com.beatconnect.controller.admin;

import br.com.beatconnect.dto.ServiceForm;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.OfferService;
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
@RequestMapping("/admin/services")
public class AdminOfferController {
    private final OfferService offers;
    private final UserService users;

    public AdminOfferController(OfferService offers, UserService users) {
        this.offers = offers;
        this.users = users;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("offers", offers.adminSearch(q, page));
        model.addAttribute("q", q);
        return "admin/services";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("serviceForm", new ServiceForm());
        formOptions(model, false);
        return "admin/service-form";
    }

    @PostMapping
    public String create(@RequestParam UUID producerId, @Valid @ModelAttribute ServiceForm serviceForm,
                         BindingResult binding, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("producerId", producerId);
            formOptions(model, false);
            return "admin/service-form";
        }
        offers.create(serviceForm, producerId);
        redirect.addFlashAttribute("success", "Serviço cadastrado.");
        return "redirect:/admin/services";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        var offer = offers.getOwned(id, principal.id(), principal.role());
        model.addAttribute("offer", offer);
        model.addAttribute("serviceForm", offers.toForm(offer));
        model.addAttribute("producerId", offer.getProducer().getId());
        formOptions(model, true);
        return "admin/service-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute ServiceForm serviceForm, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                         RedirectAttributes redirect) {
        var offer = offers.getOwned(id, principal.id(), principal.role());
        if (binding.hasErrors()) {
            model.addAttribute("offer", offer);
            model.addAttribute("producerId", offer.getProducer().getId());
            formOptions(model, true);
            return "admin/service-form";
        }
        offers.update(id, serviceForm, principal.id(), principal.role());
        redirect.addFlashAttribute("success", "Serviço atualizado.");
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirect) {
        offers.delete(id, principal.id(), principal.role());
        redirect.addFlashAttribute("success", "Serviço excluído.");
        return "redirect:/admin/services";
    }

    private void formOptions(Model model, boolean editing) {
        model.addAttribute("producers", users.allProducers());
        model.addAttribute("editing", editing);
    }
}
