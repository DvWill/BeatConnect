package br.com.beatconnect.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "beat_likes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_like_user_beat", columnNames = {"user_id", "beat_id"})
}, indexes = @Index(name = "idx_likes_beat", columnList = "beat_id"))
public class BeatLike {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beat_id", nullable = false)
    private Beat beat;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Beat getBeat() { return beat; }
    public void setBeat(Beat beat) { this.beat = beat; }
    public Instant getCreatedAt() { return createdAt; }
}
