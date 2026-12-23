package edu.it25102240.ipet.api.dto;

import edu.it25102240.ipet.domain.Verdict;

import java.util.Map;

public record StatsSummaryResponse(
    long total,
    Map<Verdict, Long> verdictCounts,
    double averageResponseTimeMs,
    Double feedbackAgreement
) {
}
