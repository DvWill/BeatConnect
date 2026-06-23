package br.com.beatconnect.repository;

import br.com.beatconnect.model.BeatLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BeatLikeRepository extends JpaRepository<BeatLike, UUID> {
    interface BeatCount {
        UUID getBeatId();
        long getTotal();
    }

    Optional<BeatLike> findByUserIdAndBeatId(UUID userId, UUID beatId);
    boolean existsByUserIdAndBeatId(UUID userId, UUID beatId);
    long countByBeatId(UUID beatId);

    @Query("select l.beat.id as beatId, count(l) as total from BeatLike l " +
            "where l.beat.id in :beatIds group by l.beat.id")
    List<BeatCount> countByBeatIds(@Param("beatIds") Collection<UUID> beatIds);

    @Query("select l.beat.id from BeatLike l where l.user.id = :userId and l.beat.id in :beatIds")
    List<UUID> findLikedBeatIds(@Param("userId") UUID userId, @Param("beatIds") Collection<UUID> beatIds);
}
