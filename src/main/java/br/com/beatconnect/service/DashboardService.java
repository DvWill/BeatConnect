package br.com.beatconnect.service;

import br.com.beatconnect.dto.AdminDashboard;
import br.com.beatconnect.dto.ProducerDashboard;
import br.com.beatconnect.model.Role;
import br.com.beatconnect.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DashboardService {
    private final UserRepository users;
    private final BeatRepository beats;
    private final ServiceOfferRepository offers;
    private final ContactMessageRepository messages;
    private final UserService userService;

    public DashboardService(UserRepository users, BeatRepository beats, ServiceOfferRepository offers,
                            ContactMessageRepository messages, UserService userService) {
        this.users = users;
        this.beats = beats;
        this.offers = offers;
        this.messages = messages;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public ProducerDashboard producer(UUID id) {
        return new ProducerDashboard(userService.get(id), beats.countByProducerId(id),
                beats.countLikesReceived(id), offers.countByProducerId(id));
    }

    @Transactional(readOnly = true)
    public AdminDashboard admin() {
        var mostLiked = beats.findMostLiked(PageRequest.of(0, 5));
        // Initialize the producer while the read-only transaction is active (open-in-view is disabled).
        mostLiked.forEach(beat -> beat.getProducer().getName());
        return new AdminDashboard(users.count(), users.countByRole(Role.PRODUTOR), beats.count(), offers.count(),
                messages.count(), mostLiked,
                users.findTop6ByRoleOrderByCreatedAtDesc(Role.PRODUTOR));
    }
}
