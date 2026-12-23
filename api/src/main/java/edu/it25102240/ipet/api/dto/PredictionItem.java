package edu.it25102240.ipet.api.dto;

import edu.it25102240.ipet.domain.Verdict;

import java.time.LocalDateTime;
import java.util.UUID;

public record PredictionItem(
    UUID id,
    LocalDateTime createdAt,
    double pDog,
    Verdict verdict,
    double confidence,
    int responseTimeMs
) {
}
