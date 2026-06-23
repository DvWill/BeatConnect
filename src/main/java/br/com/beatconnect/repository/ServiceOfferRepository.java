package br.com.beatconnect.repository;

import br.com.beatconnect.model.ServiceOffer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceOfferRepository extends JpaRepository<ServiceOffer, UUID> {
    @Override
    @EntityGraph(attributePaths = "producer")
    Page<ServiceOffer> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "producer")
    Optional<ServiceOffer> findById(UUID id);

    @EntityGraph(attributePaths = "producer")
    Page<ServiceOffer> findByActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = "producer")
    Page<ServiceOffer> findByTitleContainingIgnoreCaseOrProducerNameContainingIgnoreCase(
            String title, String producer, Pageable pageable);

    Page<ServiceOffer> findByProducerIdAndTitleContainingIgnoreCase(UUID producerId, String title, Pageable pageable);
    @EntityGraph(attributePaths = "producer")
    List<ServiceOffer> findTop6ByActiveTrueOrderByCreatedAtDesc();
    List<ServiceOffer> findByProducerId(UUID producerId);
    long countByProducerId(UUID producerId);
}
