package edu.it25102240.ipet.api;

import edu.it25102240.ipet.api.dto.ModelMetricsResponse;
import edu.it25102240.ipet.service.PredictionQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/model")
public class ModelController {
    private final PredictionQueryService queryService;

    public ModelController(PredictionQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ModelMetricsResponse model() {
        return queryService.model();
    }
}
