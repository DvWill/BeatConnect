package br.com.beatconnect.repository;

import br.com.beatconnect.model.Beat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BeatRepository extends JpaRepository<Beat, UUID>, JpaSpecificationExecutor<Beat> {
    @Override
    @EntityGraph(attributePaths = "producer")
    Page<Beat> findAll(org.springframework.data.jpa.domain.Specification<Beat> specification, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "producer")
    Optional<Beat> findById(UUID id);

    @EntityGraph(attributePaths = "producer")
    List<Beat> findTop6ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "producer")
    Page<Beat> findByProducerIdAndTitleContainingIgnoreCase(UUID producerId, String title, Pageable pageable);

    List<Beat> findByProducerId(UUID producerId);
    long countByProducerId(UUID producerId);

    @Query("select coalesce(count(l), 0) from BeatLike l where l.beat.producer.id = :producerId")
    long countLikesReceived(@Param("producerId") UUID producerId);

    @Query("select b from Beat b left join BeatLike l on l.beat = b group by b order by count(l) desc, b.createdAt desc")
    List<Beat> findMostLiked(Pageable pageable);
}
