package edu.it25102240.ipet.api.dto;

import java.time.LocalDate;

public record DailyUploadResponse(LocalDate date, long uploads) {
}
