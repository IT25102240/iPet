package edu.it25102240.ipet.api.dto;

public record ConfidenceBinResponse(int lowerBoundPercent, int upperBoundPercent, long count) {
}
