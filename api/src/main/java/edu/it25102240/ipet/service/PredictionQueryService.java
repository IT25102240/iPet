package edu.it25102240.ipet.service;

import edu.it25102240.ipet.api.dto.ConfidenceBinResponse;
import edu.it25102240.ipet.api.dto.DailyUploadResponse;
import edu.it25102240.ipet.api.dto.ModelMetricsResponse;
import edu.it25102240.ipet.api.dto.PageResponse;
import edu.it25102240.ipet.api.dto.PredictionItem;
import edu.it25102240.ipet.api.dto.StatsSummaryResponse;
import edu.it25102240.ipet.domain.Verdict;
import edu.it25102240.ipet.error.ApiException;
import edu.it25102240.ipet.model.ModelMetadata;
import edu.it25102240.ipet.model.ModelMetadataProvider;
import edu.it25102240.ipet.persistence.ModelVersion;
import edu.it25102240.ipet.persistence.ModelVersionRepository;
import edu.it25102240.ipet.persistence.Prediction;
import edu.it25102240.ipet.persistence.PredictionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PredictionQueryService {
    private final PredictionRepository predictions;
    private final ModelVersionRepository modelVersions;
    private final ModelMetadataProvider metadataProvider;

    public PredictionQueryService(PredictionRepository predictions, ModelVersionRepository modelVersions,
                                  ModelMetadataProvider metadataProvider) {
        this.predictions = predictions;
        this.modelVersions = modelVersions;
        this.metadataProvider = metadataProvider;
    }

    public PageResponse<PredictionItem> recent(int page, int size, Verdict verdict) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid pagination",
                "Page must be non-negative and size must be between 1 and 100.");
        }
        Page<Prediction> result = verdict == null
            ? predictions.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
            : predictions.findByVerdictOrderByCreatedAtDesc(verdict, PageRequest.of(page, size));
        List<PredictionItem> content = result.getContent().stream().map(this::toItem).toList();
        return new PageResponse<>(content, result.getNumber(), result.getSize(),
            result.getTotalElements(), result.getTotalPages());
    }

    public StatsSummaryResponse summary() {
        Object[] aggregate = predictions.findSummaryAggregate().get(0);
        long total = ((Number) aggregate[0]).longValue();
        double averageMs = aggregate[1] == null ? 0 : ((Number) aggregate[1]).doubleValue();
        long positiveFeedback = aggregate[2] == null ? 0 : ((Number) aggregate[2]).longValue();
        long feedbackCount = ((Number) aggregate[3]).longValue();

        Map<Verdict, Long> counts = new EnumMap<>(Verdict.class);
        for (Verdict verdict : Verdict.values()) {
            counts.put(verdict, predictions.countByVerdict(verdict));
        }
        Double agreement = feedbackCount == 0 ? null : (double) positiveFeedback / feedbackCount;
        return new StatsSummaryResponse(total, counts, averageMs, agreement);
    }

    public List<DailyUploadResponse> daily(int days) {
        if (days < 1 || days > 365) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid days",
                "The days parameter must be between 1 and 365.");
        }
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate start = today.minusDays(days - 1L);
        List<Object[]> rows = predictions.countDailySince(start.atStartOfDay());
        Map<LocalDate, Long> uploadsByDate = new HashMap<>();
        for (Object[] row : rows) {
            LocalDate date = row[0] instanceof Date sqlDate ? sqlDate.toLocalDate() : (LocalDate) row[0];
            uploadsByDate.put(date, ((Number) row[1]).longValue());
        }
        List<DailyUploadResponse> result = new ArrayList<>(days);
        for (int offset = 0; offset < days; offset++) {
            LocalDate date = start.plusDays(offset);
            result.add(new DailyUploadResponse(date, uploadsByDate.getOrDefault(date, 0L)));
        }
        return result;
    }

    public List<ConfidenceBinResponse> confidence() {
        Map<Integer, Long> countByBin = new HashMap<>();
        for (Object[] row : predictions.countConfidenceBins()) {
            countByBin.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
        }
        List<ConfidenceBinResponse> result = new ArrayList<>(10);
        for (int bin = 0; bin < 10; bin++) {
            result.add(new ConfidenceBinResponse(bin * 10, (bin + 1) * 10,
                countByBin.getOrDefault(bin, 0L)));
        }
        return result;
    }

    public ModelMetricsResponse model() {
        ModelVersion active = modelVersions.findFirstByActiveTrue()
            .orElseThrow(() -> new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Model unavailable",
                "There is no active model version configured."));
        ModelMetadata metadata = metadataProvider.get();
        if (!active.getCode().equals(metadata.version())) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Model configuration mismatch",
                "The active database model does not match the deployed model metadata.");
        }
        return new ModelMetricsResponse(
            active.getCode(),
            active.getAccuracy().doubleValue(),
            active.getRocAuc().doubleValue(),
            active.getCatRecall().doubleValue(),
            metadata.macroF1(),
            active.getThreshold().doubleValue()
        );
    }

    private PredictionItem toItem(Prediction prediction) {
        return new PredictionItem(
            prediction.getId(),
            prediction.getCreatedAt(),
            prediction.getPDog().doubleValue(),
            prediction.getVerdict(),
            prediction.getConfidence().doubleValue(),
            prediction.getLatencyMs()
        );
    }
}
