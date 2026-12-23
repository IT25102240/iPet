package edu.it25102240.ipet.persistence;

import edu.it25102240.ipet.domain.Verdict;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "prediction")
public class Prediction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private ModelVersion model;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "p_dog", nullable = false, precision = 6, scale = 5)
    private BigDecimal pDog;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Verdict verdict;

    @Column(nullable = false, precision = 6, scale = 5)
    private BigDecimal confidence;

    @Column(name = "latency_ms", nullable = false)
    private int latencyMs;

    @Column(name = "image_sha256", nullable = false, length = 64)
    private String imageSha256;

    @Column(name = "size_bytes", nullable = false)
    private int sizeBytes;

    @Column(name = "client_hash", length = 64)
    private String clientHash;

    @Column(name = "feedback_correct")
    private Boolean feedbackCorrect;

    @Column(name = "feedback_at")
    private LocalDateTime feedbackAt;

    protected Prediction() {
    }

    public Prediction(ModelVersion model, LocalDateTime createdAt, BigDecimal pDog,
                      Verdict verdict, BigDecimal confidence, int latencyMs,
                      String imageSha256, int sizeBytes, String clientHash) {
        this.model = model;
        this.createdAt = createdAt;
        this.pDog = pDog;
        this.verdict = verdict;
        this.confidence = confidence;
        this.latencyMs = latencyMs;
        this.imageSha256 = imageSha256;
        this.sizeBytes = sizeBytes;
        this.clientHash = clientHash;
    }

    public UUID getId() {
        return id;
    }

    public ModelVersion getModel() {
        return model;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getPDog() {
        return pDog;
    }

    public Verdict getVerdict() {
        return verdict;
    }

    public BigDecimal getConfidence() {
        return confidence;
    }

    public int getLatencyMs() {
        return latencyMs;
    }

    public String getImageSha256() {
        return imageSha256;
    }

    public int getSizeBytes() {
        return sizeBytes;
    }

    public String getClientHash() {
        return clientHash;
    }

    public Boolean getFeedbackCorrect() {
        return feedbackCorrect;
    }

    public LocalDateTime getFeedbackAt() {
        return feedbackAt;
    }
}
