package br.com.beatconnect.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "beats", indexes = {
        @Index(name = "idx_beats_producer", columnList = "producer_id"),
        @Index(name = "idx_beats_title", columnList = "title"),
        @Index(name = "idx_beats_genre", columnList = "genre"),
        @Index(name = "idx_beats_bpm", columnList = "bpm"),
        @Index(name = "idx_beats_price", columnList = "price"),
        @Index(name = "idx_beats_license", columnList = "license_type"),
        @Index(name = "idx_beats_created_at", columnList = "created_at")
})
public class Beat extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 1200)
    private String description;

    @Column(nullable = false, length = 60)
    private String genre;

    @Column(nullable = false)
    private int bpm;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "license_type", nullable = false, length = 20)
    private LicenseType licenseType;

    @Column(name = "cover_url", nullable = false, length = 700)
    private String coverUrl;

    @Column(name = "audio_url", nullable = false, length = 700)
    private String audioUrl;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producer_id", nullable = false)
    private User producer;

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public int getBpm() { return bpm; }
    public void setBpm(int bpm) { this.bpm = bpm; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public LicenseType getLicenseType() { return licenseType; }
    public void setLicenseType(LicenseType licenseType) { this.licenseType = licenseType; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
    public User getProducer() { return producer; }
    public void setProducer(User producer) { this.producer = producer; }
}
