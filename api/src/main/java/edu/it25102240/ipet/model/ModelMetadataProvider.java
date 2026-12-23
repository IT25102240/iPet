package edu.it25102240.ipet.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;

@Component
public class ModelMetadataProvider {
    private final ModelMetadata metadata;

    public ModelMetadataProvider(
        ObjectMapper objectMapper,
        @Value("classpath:model/model_metadata.json") Resource resource
    ) throws IOException {
        try (var input = resource.getInputStream()) {
            this.metadata = objectMapper.readValue(input, ModelMetadata.class);
        }
        double[] metrics = {
            metadata.threshold(), metadata.accuracy(), metadata.rocAuc(),
            metadata.catRecall(), metadata.macroF1()
        };
        if (metadata.version() == null || metadata.version().isBlank()
            || Arrays.stream(metrics).anyMatch(value -> !Double.isFinite(value) || value < 0 || value > 1)) {
            throw new IllegalStateException("Model metadata contains invalid version or metric values.");
        }
    }

    public ModelMetadata get() {
        return metadata;
    }
}
