package br.com.beatconnect.service;

import br.com.beatconnect.dto.*;
import br.com.beatconnect.exception.ForbiddenOperationException;
import br.com.beatconnect.exception.ResourceNotFoundException;
import br.com.beatconnect.model.*;
import br.com.beatconnect.repository.BeatLikeRepository;
import br.com.beatconnect.repository.BeatRepository;
import br.com.beatconnect.repository.CommentRepository;
import br.com.beatconnect.util.TextSanitizer;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BeatService {
    private final BeatRepository beats;
    private final BeatLikeRepository likes;
    private final CommentRepository comments;
    private final UserService userService;
    private final FileStorageService storage;

    public BeatService(BeatRepository beats, BeatLikeRepository likes, CommentRepository comments,
                       UserService userService, FileStorageService storage) {
        this.beats = beats;
        this.likes = likes;
        this.comments = comments;
        this.userService = userService;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public Page<BeatCard> search(BeatFilter filter, int page, UUID currentUserId) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 12, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Beat> result = beats.findAll(specification(filter), pageable);
        return toCards(result, currentUserId);
    }

    @Transactional(readOnly = true)
    public Page<BeatCard> producerBeats(UUID producerId, String query, int page, UUID currentUserId) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Beat> result = beats.findByProducerIdAndTitleContainingIgnoreCase(producerId,
                query == null ? "" : TextSanitizer.clean(query), pageable);
        return toCards(result, currentUserId);
    }

    @Transactional(readOnly = true)
    public List<BeatCard> latest(UUID currentUserId) {
        return toCards(beats.findTop6ByOrderByCreatedAtDesc(), currentUserId);
    }

    @Transactional(readOnly = true)
    public Beat get(UUID id) {
        return beats.findById(id).orElseThrow(() -> new ResourceNotFoundException("Beat não encontrado."));
    }

    @Transactional(readOnly = true)
    public BeatDetails details(UUID id, UUID currentUserId) {
        Beat beat = get(id);
        return new BeatDetails(beat, likes.countByBeatId(id),
                currentUserId != null && likes.existsByUserIdAndBeatId(currentUserId, id),
                comments.findByBeatIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public Beat create(BeatForm form, UUID producerId) {
        if (form.getCover() == null || form.getCover().isEmpty()) throw new IllegalArgumentException("A capa é obrigatória.");
        if (form.getAudio() == null || form.getAudio().isEmpty()) throw new IllegalArgumentException("O arquivo de áudio é obrigatório.");

        String coverUrl = storage.uploadCover(form.getCover());
        String audioUrl = null;
        try {
            audioUrl = storage.uploadAudio(form.getAudio());
            Beat beat = new Beat();
            applyForm(beat, form);
            beat.setCoverUrl(coverUrl);
            beat.setAudioUrl(audioUrl);
            beat.setProducer(userService.get(producerId));
            return beats.save(beat);
        } catch (RuntimeException ex) {
            storage.deleteByPublicUrl(coverUrl);
            storage.deleteByPublicUrl(audioUrl);
            throw ex;
        }
    }

    @Transactional
    public Beat update(UUID id, BeatForm form, UUID actorId, Role actorRole) {
        Beat beat = getOwned(id, actorId, actorRole);
        String oldCover = beat.getCoverUrl();
        String oldAudio = beat.getAudioUrl();
        String newCover = null;
        String newAudio = null;
        try {
            if (form.getCover() != null && !form.getCover().isEmpty()) newCover = storage.uploadCover(form.getCover());
            if (form.getAudio() != null && !form.getAudio().isEmpty()) newAudio = storage.uploadAudio(form.getAudio());
            applyForm(beat, form);
            if (newCover != null) beat.setCoverUrl(newCover);
            if (newAudio != null) beat.setAudioUrl(newAudio);
            Beat saved = beats.save(beat);
            if (newCover != null) storage.deleteByPublicUrl(oldCover);
            if (newAudio != null) storage.deleteByPublicUrl(oldAudio);
            return saved;
        } catch (RuntimeException ex) {
            storage.deleteByPublicUrl(newCover);
            storage.deleteByPublicUrl(newAudio);
            throw ex;
        }
    }

    @Transactional
    public void delete(UUID id, UUID actorId, Role actorRole) {
        Beat beat = getOwned(id, actorId, actorRole);
        beats.delete(beat);
        storage.deleteByPublicUrl(beat.getCoverUrl());
        storage.deleteByPublicUrl(beat.getAudioUrl());
    }

    @Transactional(readOnly = true)
    public Beat getOwned(UUID id, UUID actorId, Role role) {
        Beat beat = get(id);
        if (role != Role.ADMIN && !beat.getProducer().getId().equals(actorId)) {
            throw new ForbiddenOperationException("Você só pode alterar seus próprios beats.");
        }
        return beat;
    }

    public BeatForm toForm(Beat beat) {
        BeatForm form = new BeatForm();
        form.setTitle(beat.getTitle());
        form.setDescription(beat.getDescription());
        form.setGenre(beat.getGenre());
        form.setBpm(beat.getBpm());
        form.setPrice(beat.getPrice());
        form.setLicenseType(beat.getLicenseType());
        return form;
    }

    private void applyForm(Beat beat, BeatForm form) {
        beat.setTitle(TextSanitizer.clean(form.getTitle()));
        beat.setDescription(TextSanitizer.clean(form.getDescription()));
        beat.setGenre(TextSanitizer.clean(form.getGenre()));
        beat.setBpm(form.getBpm());
        beat.setPrice(form.getPrice());
        beat.setLicenseType(form.getLicenseType());
    }

    private Specification<Beat> specification(BeatFilter filter) {
        Specification<Beat> spec = (root, query, cb) -> cb.conjunction();
        if (hasText(filter.getTitle())) spec = spec.and((r, q, cb) -> cb.like(cb.lower(r.get("title")), like(filter.getTitle())));
        if (hasText(filter.getProducer())) spec = spec.and((r, q, cb) -> {
            var producer = r.join("producer", JoinType.INNER);
            String term = like(filter.getProducer());
            return cb.or(cb.like(cb.lower(producer.get("name")), term), cb.like(cb.lower(producer.get("username")), term));
        });
        if (hasText(filter.getGenre())) spec = spec.and((r, q, cb) -> cb.equal(cb.lower(r.get("genre")), TextSanitizer.lower(filter.getGenre())));
        if (filter.getBpmMin() != null) spec = spec.and((r, q, cb) -> cb.ge(r.get("bpm"), filter.getBpmMin()));
        if (filter.getBpmMax() != null) spec = spec.and((r, q, cb) -> cb.le(r.get("bpm"), filter.getBpmMax()));
        if (filter.getPriceMin() != null) spec = spec.and((r, q, cb) -> cb.ge(r.get("price"), filter.getPriceMin()));
        if (filter.getPriceMax() != null) spec = spec.and((r, q, cb) -> cb.le(r.get("price"), filter.getPriceMax()));
        if (filter.getLicenseType() != null) spec = spec.and((r, q, cb) -> cb.equal(r.get("licenseType"), filter.getLicenseType()));
        return spec;
    }

    private Page<BeatCard> toCards(Page<Beat> page, UUID currentUserId) {
        return new PageImpl<>(toCards(page.getContent(), currentUserId), page.getPageable(), page.getTotalElements());
    }

    private List<BeatCard> toCards(List<Beat> beatList, UUID currentUserId) {
        if (beatList.isEmpty()) return List.of();
        List<UUID> ids = beatList.stream().map(Beat::getId).toList();
        Map<UUID, Long> likeCounts = likes.countByBeatIds(ids).stream()
                .collect(Collectors.toMap(BeatLikeRepository.BeatCount::getBeatId, BeatLikeRepository.BeatCount::getTotal));
        Map<UUID, Long> commentCounts = comments.countByBeatIds(ids).stream()
                .collect(Collectors.toMap(CommentRepository.BeatCount::getBeatId, CommentRepository.BeatCount::getTotal));
        Set<UUID> liked = currentUserId == null ? Set.of() : new HashSet<>(likes.findLikedBeatIds(currentUserId, ids));
        return beatList.stream().map(beat -> new BeatCard(beat, likeCounts.getOrDefault(beat.getId(), 0L),
                commentCounts.getOrDefault(beat.getId(), 0L), liked.contains(beat.getId()))).toList();
    }

    private boolean hasText(String value) { return value != null && !value.isBlank(); }
    private String like(String value) { return "%" + TextSanitizer.lower(value) + "%"; }
}
