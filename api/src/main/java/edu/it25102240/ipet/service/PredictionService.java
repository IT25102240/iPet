package edu.it25102240.ipet.service;

import ai.onnxruntime.OrtException;
import edu.it25102240.ipet.api.dto.PredictionResponse;
import edu.it25102240.ipet.domain.Verdict;
import edu.it25102240.ipet.error.ApiException;
import edu.it25102240.ipet.model.CnnClassifier;
import edu.it25102240.ipet.model.ModelMetadata;
import edu.it25102240.ipet.model.ModelMetadataProvider;
import edu.it25102240.ipet.persistence.ModelVersion;
import edu.it25102240.ipet.persistence.ModelVersionRepository;
import edu.it25102240.ipet.persistence.Prediction;
import edu.it25102240.ipet.privacy.ClientIdentityService;
import edu.it25102240.ipet.upload.ImageUploadValidator;
import edu.it25102240.ipet.upload.ValidatedImage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;

@Service
public class PredictionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PredictionService.class);
    private static final double VERDICT_MARGIN = 0.15;

    private final ImageUploadValidator uploadValidator;
    private final CnnClassifier classifier;
    private final ModelVersionRepository modelVersions;
    private final ModelMetadataProvider metadataProvider;
    private final PredictionWriter predictionWriter;
    private final ClientIdentityService clientIdentityService;

    public PredictionService(ImageUploadValidator uploadValidator, CnnClassifier classifier,
                             ModelVersionRepository modelVersions, ModelMetadataProvider metadataProvider,
                             PredictionWriter predictionWriter, ClientIdentityService clientIdentityService) {
        this.uploadValidator = uploadValidator;
        this.classifier = classifier;
        this.modelVersions = modelVersions;
        this.metadataProvider = metadataProvider;
        this.predictionWriter = predictionWriter;
        this.clientIdentityService = clientIdentityService;
    }

    public PredictionResponse predict(MultipartFile file, String remoteAddress) {
        long startNanos = System.nanoTime();
        ValidatedImage upload = uploadValidator.validate(file);
        ModelVersion model = modelVersions.findFirstByActiveTrue()
            .orElseThrow(() -> new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Model unavailable",
                "There is no active model version configured."));
        ModelMetadata metadata = metadataProvider.get();
        if (!model.getCode().equals(metadata.version())
            || model.getThreshold().compareTo(BigDecimal.valueOf(metadata.threshold())) != 0) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Model configuration mismatch",
                "The active database model does not match the deployed model metadata.");
        }

        float probability;
        try {
            probability = classifier.pDog(upload.image());
        } catch (OrtException exception) {
            LOGGER.error("ONNX inference failed.", exception);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Classifier unavailable",
                "The image could not be classified right now.");
        }
        double pDog = probability;
        double threshold = model.getThreshold().doubleValue();
        Verdict verdict = pDog >= threshold + VERDICT_MARGIN
            ? Verdict.Dog
            : pDog <= threshold - VERDICT_MARGIN ? Verdict.Cat : Verdict.NotSure;
        double confidence = Math.max(pDog, 1 - pDog);
        int latencyMs = (int) Math.min(Integer.MAX_VALUE,
            Math.max(0, (System.nanoTime() - startNanos) / 1_000_000L));
        String clientHash = clientIdentityService.hashAddress(remoteAddress);

        Prediction saved = predictionWriter.save(
            model.getId(),
            LocalDateTime.now(ZoneOffset.UTC),
            BigDecimal.valueOf(pDog).setScale(5, RoundingMode.HALF_UP),
            verdict,
            BigDecimal.valueOf(confidence).setScale(5, RoundingMode.HALF_UP),
            latencyMs,
            sha256(upload.bytes()),
            upload.bytes().length,
            clientHash
        );
        return new PredictionResponse(
            saved.getId(),
            saved.getVerdict(),
            saved.getPDog().doubleValue(),
            saved.getConfidence().doubleValue(),
            saved.getLatencyMs(),
            model.getCode()
        );
    }

    private String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available in this Java runtime.", exception);
        }
    }
}
