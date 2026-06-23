package br.com.beatconnect.controller;

import br.com.beatconnect.dto.*;
import br.com.beatconnect.security.AppUserPrincipal;
import br.com.beatconnect.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicController {
    private final BeatService beatService;
    private final OfferService offerService;
    private final UserService userService;
    private final ContactService contactService;

    public PublicController(BeatService beatService, OfferService offerService, UserService userService,
                            ContactService contactService) {
        this.beatService = beatService;
        this.offerService = offerService;
        this.userService = userService;
        this.contactService = contactService;
    }

    @GetMapping("/sobre")
    public String about() { return "public/about"; }

    @GetMapping({"/", "/feed", "/produtos"})
    public String feed(@ModelAttribute("filter") BeatFilter filter,
                       @RequestParam(defaultValue = "0") int page,
                       @AuthenticationPrincipal AppUserPrincipal principal, Model model,
                       jakarta.servlet.http.HttpServletRequest request) {
        Page<BeatCard> beats = beatService.search(filter, page, principal == null ? null : principal.id());
        boolean productsPage = request.getRequestURI().equals("/produtos");
        model.addAttribute("beats", beats);
        model.addAttribute("productsPage", productsPage);
        if (!productsPage) model.addAttribute("featuredProducers", userService.featuredProducers());
        return "public/feed";
    }

    @GetMapping("/servicos")
    public String services(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("offers", offerService.publicOffers(page));
        return "public/services";
    }

    @GetMapping("/contato")
    public String contactForm(Model model) {
        if (!model.containsAttribute("contactForm")) model.addAttribute("contactForm", new ContactForm());
        return "public/contact";
    }

    @PostMapping("/contato")
    public String contact(@Valid @ModelAttribute ContactForm contactForm, BindingResult binding,
                          RedirectAttributes redirect) {
        if (binding.hasErrors()) return "public/contact";
        contactService.create(contactForm);
        redirect.addFlashAttribute("success", "Mensagem recebida. Nossa equipe responderá pelo e-mail informado.");
        return "redirect:/contato";
    }

    @GetMapping("/produtores/{username}")
    public String producer(@PathVariable String username, @RequestParam(defaultValue = "0") int page,
                           @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        var producer = userService.getByUsername(username);
        model.addAttribute("producer", producer);
        model.addAttribute("beats", beatService.producerBeats(producer.getId(), "", page,
                principal == null ? null : principal.id()));
        model.addAttribute("offers", offerService.producerOffers(producer.getId(), "", 0));
        return "public/producer-profile";
    }
}
