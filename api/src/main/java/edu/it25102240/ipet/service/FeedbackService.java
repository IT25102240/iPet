package edu.it25102240.ipet.service;

import edu.it25102240.ipet.error.ApiException;
import edu.it25102240.ipet.persistence.PredictionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class FeedbackService {
    private final PredictionRepository predictions;

    public FeedbackService(PredictionRepository predictions) {
        this.predictions = predictions;
    }

    @Transactional
    public void record(UUID predictionId, boolean correct) {
        int changed = predictions.recordFeedbackOnce(predictionId, correct, LocalDateTime.now(ZoneOffset.UTC));
        if (changed == 0) {
            if (!predictions.existsById(predictionId)) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Prediction not found",
                    "No prediction exists with the supplied id.");
            }
            throw new ApiException(HttpStatus.CONFLICT, "Feedback already recorded",
                "Feedback can only be submitted once for a prediction.");
        }
    }
}
