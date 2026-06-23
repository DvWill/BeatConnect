package br.com.beatconnect.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "comments", indexes = {
        @Index(name = "idx_comments_beat_created", columnList = "beat_id, created_at"),
        @Index(name = "idx_comments_user", columnList = "user_id")
})
public class Comment extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 600)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beat_id", nullable = false)
    private Beat beat;

    public UUID getId() { return id; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Beat getBeat() { return beat; }
    public void setBeat(Beat beat) { this.beat = beat; }
}
