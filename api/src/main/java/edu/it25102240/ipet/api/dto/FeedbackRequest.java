package edu.it25102240.ipet.api.dto;

import jakarta.validation.constraints.NotNull;

public record FeedbackRequest(@NotNull Boolean correct) {
}
