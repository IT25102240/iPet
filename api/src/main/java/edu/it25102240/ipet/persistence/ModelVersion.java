package edu.it25102240.ipet.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "model_version")
public class ModelVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal accuracy;

    @Column(name = "roc_auc", nullable = false, precision = 5, scale = 4)
    private BigDecimal rocAuc;

    @Column(name = "cat_recall", nullable = false, precision = 5, scale = 4)
    private BigDecimal catRecall;

    @Column(nullable = false, precision = 4, scale = 3)
    private BigDecimal threshold;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected ModelVersion() {
    }

    public ModelVersion(String code, BigDecimal accuracy, BigDecimal rocAuc,
                        BigDecimal catRecall, BigDecimal threshold, boolean active,
                        LocalDateTime createdAt) {
        this.code = code;
        this.accuracy = accuracy;
        this.rocAuc = rocAuc;
        this.catRecall = catRecall;
        this.threshold = threshold;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getAccuracy() {
        return accuracy;
    }

    public BigDecimal getRocAuc() {
        return rocAuc;
    }

    public BigDecimal getCatRecall() {
        return catRecall;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
