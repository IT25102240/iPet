package edu.it25102240.ipet.api.dto;

import edu.it25102240.ipet.domain.Verdict;

import java.util.UUID;

public record PredictionResponse(
    UUID id,
    Verdict verdict,
    double pDog,
    double confidence,
    long responseTimeMs,
    String modelVersion
) {
}
