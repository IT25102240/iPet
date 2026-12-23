package edu.it25102240.ipet.api;

import edu.it25102240.ipet.api.dto.FeedbackRequest;
import edu.it25102240.ipet.api.dto.PageResponse;
import edu.it25102240.ipet.api.dto.PredictionItem;
import edu.it25102240.ipet.api.dto.PredictionResponse;
import edu.it25102240.ipet.domain.Verdict;
import edu.it25102240.ipet.service.FeedbackService;
import edu.it25102240.ipet.service.PredictionQueryService;
import edu.it25102240.ipet.service.PredictionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class PredictionController {
    private final PredictionService predictionService;
    private final FeedbackService feedbackService;
    private final PredictionQueryService queryService;

    public PredictionController(PredictionService predictionService, FeedbackService feedbackService,
                                PredictionQueryService queryService) {
        this.predictionService = predictionService;
        this.feedbackService = feedbackService;
        this.queryService = queryService;
    }

    @PostMapping(value = "/predictions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PredictionResponse predict(@RequestPart("image") MultipartFile image,
                                     HttpServletRequest request) {
        return predictionService.predict(image, request.getRemoteAddr());
    }

    @PostMapping("/predictions/{id}/feedback")
    public ResponseEntity<Void> feedback(@PathVariable UUID id,
                                         @Valid @RequestBody FeedbackRequest request) {
        feedbackService.record(id, request.correct());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/predictions")
    public PageResponse<PredictionItem> recent(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) Verdict verdict
    ) {
        return queryService.recent(page, size, verdict);
    }
}
