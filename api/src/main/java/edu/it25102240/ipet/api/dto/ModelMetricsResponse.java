package edu.it25102240.ipet.api.dto;

public record ModelMetricsResponse(
    String version,
    double accuracy,
    double rocAuc,
    double catRecall,
    double macroF1,
    double threshold
) {
}
