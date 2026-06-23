package br.com.beatconnect.service;

import br.com.beatconnect.dto.ServiceForm;
import br.com.beatconnect.exception.ForbiddenOperationException;
import br.com.beatconnect.exception.ResourceNotFoundException;
import br.com.beatconnect.model.Role;
import br.com.beatconnect.model.ServiceOffer;
import br.com.beatconnect.repository.ServiceOfferRepository;
import br.com.beatconnect.util.TextSanitizer;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OfferService {
    private final ServiceOfferRepository offers;
    private final UserService userService;

    public OfferService(ServiceOfferRepository offers, UserService userService) {
        this.offers = offers;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Page<ServiceOffer> publicOffers(int page) {
        return offers.findByActiveTrue(PageRequest.of(Math.max(page, 0), 12, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @Transactional(readOnly = true)
    public List<ServiceOffer> featured() { return offers.findTop6ByActiveTrueOrderByCreatedAtDesc(); }

    @Transactional(readOnly = true)
    public Page<ServiceOffer> producerOffers(UUID producerId, String query, int page) {
        return offers.findByProducerIdAndTitleContainingIgnoreCase(producerId,
                query == null ? "" : TextSanitizer.clean(query),
                PageRequest.of(Math.max(page, 0), 10, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @Transactional(readOnly = true)
    public Page<ServiceOffer> adminSearch(String query, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 15, Sort.by(Sort.Direction.DESC, "createdAt"));
        if (query == null || query.isBlank()) return offers.findAll(pageable);
        String clean = TextSanitizer.clean(query);
        return offers.findByTitleContainingIgnoreCaseOrProducerNameContainingIgnoreCase(clean, clean, pageable);
    }

    @Transactional(readOnly = true)
    public ServiceOffer get(UUID id) {
        return offers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Serviço não encontrado."));
    }

    @Transactional
    public ServiceOffer create(ServiceForm form, UUID producerId) {
        ServiceOffer offer = new ServiceOffer();
        apply(offer, form);
        offer.setProducer(userService.get(producerId));
        return offers.save(offer);
    }

    @Transactional
    public ServiceOffer update(UUID id, ServiceForm form, UUID actorId, Role role) {
        ServiceOffer offer = getOwned(id, actorId, role);
        apply(offer, form);
        return offers.save(offer);
    }

    @Transactional
    public void delete(UUID id, UUID actorId, Role role) {
        offers.delete(getOwned(id, actorId, role));
    }

    public ServiceOffer getOwned(UUID id, UUID actorId, Role role) {
        ServiceOffer offer = get(id);
        if (role != Role.ADMIN && !offer.getProducer().getId().equals(actorId)) {
            throw new ForbiddenOperationException("Você só pode alterar seus próprios serviços.");
        }
        return offer;
    }

    public ServiceForm toForm(ServiceOffer offer) {
        ServiceForm form = new ServiceForm();
        form.setTitle(offer.getTitle());
        form.setDescription(offer.getDescription());
        form.setPrice(offer.getPrice());
        form.setCategory(offer.getCategory());
        form.setActive(offer.isActive());
        return form;
    }

    private void apply(ServiceOffer offer, ServiceForm form) {
        offer.setTitle(TextSanitizer.clean(form.getTitle()));
        offer.setDescription(TextSanitizer.clean(form.getDescription()));
        offer.setPrice(form.getPrice());
        offer.setCategory(form.getCategory());
        offer.setActive(form.isActive());
    }
}
