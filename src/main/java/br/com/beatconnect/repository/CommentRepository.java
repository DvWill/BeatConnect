package br.com.beatconnect.repository;

import br.com.beatconnect.model.Comment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {
    interface BeatCount {
        UUID getBeatId();
        long getTotal();
    }

    @EntityGraph(attributePaths = "user")
    List<Comment> findByBeatIdOrderByCreatedAtAsc(UUID beatId);
    long countByBeatId(UUID beatId);

    @Query("select c.beat.id as beatId, count(c) as total from Comment c " +
            "where c.beat.id in :beatIds group by c.beat.id")
    List<BeatCount> countByBeatIds(@Param("beatIds") Collection<UUID> beatIds);
}
