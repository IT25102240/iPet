package edu.it25102240.ipet.service;

import edu.it25102240.ipet.domain.Verdict;
import edu.it25102240.ipet.persistence.ModelVersion;
import edu.it25102240.ipet.persistence.ModelVersionRepository;
import edu.it25102240.ipet.persistence.Prediction;
import edu.it25102240.ipet.persistence.PredictionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PredictionWriter {
    private final ModelVersionRepository modelVersions;
    private final PredictionRepository predictions;

    public PredictionWriter(ModelVersionRepository modelVersions, PredictionRepository predictions) {
        this.modelVersions = modelVersions;
        this.predictions = predictions;
    }

    @Transactional
    public Prediction save(int modelId, LocalDateTime createdAt, BigDecimal pDog, Verdict verdict,
                           BigDecimal confidence, int latencyMs, String imageSha256, int sizeBytes,
                           String clientHash) {
        ModelVersion model = modelVersions.getReferenceById(modelId);
        Prediction prediction = new Prediction(model, createdAt, pDog, verdict, confidence, latencyMs,
            imageSha256, sizeBytes, clientHash);
        return predictions.save(prediction);
    }
}
