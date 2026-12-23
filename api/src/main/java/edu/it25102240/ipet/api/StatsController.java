package edu.it25102240.ipet.api;

import edu.it25102240.ipet.api.dto.ConfidenceBinResponse;
import edu.it25102240.ipet.api.dto.DailyUploadResponse;
import edu.it25102240.ipet.api.dto.StatsSummaryResponse;
import edu.it25102240.ipet.service.PredictionQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {
    private final PredictionQueryService queryService;

    public StatsController(PredictionQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/summary")
    public StatsSummaryResponse summary() {
        return queryService.summary();
    }

    @GetMapping("/daily")
    public List<DailyUploadResponse> daily(@RequestParam(defaultValue = "30") int days) {
        return queryService.daily(days);
    }

    @GetMapping("/confidence")
    public List<ConfidenceBinResponse> confidence() {
        return queryService.confidence();
    }
}
