package edu.it25102240.ipet.api;

import edu.it25102240.ipet.persistence.ModelVersion;
import edu.it25102240.ipet.persistence.ModelVersionRepository;
import edu.it25102240.ipet.persistence.Prediction;
import edu.it25102240.ipet.persistence.PredictionRepository;
import edu.it25102240.ipet.domain.Verdict;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PredictionFlowIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ModelVersionRepository modelVersions;

    @Autowired
    private PredictionRepository predictions;

    @BeforeEach
    void setUp() {
        predictions.deleteAll();
        modelVersions.deleteAll();
        modelVersions.save(new ModelVersion(
            "cnn-v2",
            new BigDecimal("0.7550"),
            new BigDecimal("0.8271"),
            new BigDecimal("0.3600"),
            new BigDecimal("0.500"),
            true,
            LocalDateTime.now(ZoneOffset.UTC)
        ));
    }

    @Test
    void catPhotoPostClassifiesAndPersistsOnlyPredictionMetadata() throws Exception {
        byte[] imageBytes = Files.readAllBytes(
            new ClassPathResource("parity/cat_00.jpg").getFile().toPath()
        );
        MockMultipartFile image = new MockMultipartFile(
            "image", "cat.jpg", MediaType.IMAGE_JPEG_VALUE, imageBytes
        );

        mockMvc.perform(multipart("/api/v1/predictions").file(image))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.verdict").value("NotSure"))
            .andExpect(jsonPath("$.modelVersion").value("cnn-v2"))
            .andExpect(jsonPath("$.pDog").value(0.47817))
            .andExpect(jsonPath("$.confidence").value(0.52183))
            .andExpect(jsonPath("$.id").value(matchesPattern(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
            )));

        assertEquals(1, predictions.count());
        var stored = predictions.findAll().get(0);
        assertEquals(imageBytes.length, stored.getSizeBytes());
        assertEquals(64, stored.getImageSha256().length());
        assertEquals(64, stored.getClientHash().length());
    }

    @Test
    void feedbackCanBeRecordedOnlyOnce() throws Exception {
        ModelVersion model = modelVersions.findFirstByActiveTrue().orElseThrow();
        Prediction prediction = predictions.save(new Prediction(
            model,
            LocalDateTime.now(ZoneOffset.UTC),
            new BigDecimal("0.90000"),
            Verdict.Dog,
            new BigDecimal("0.90000"),
            100,
            "0".repeat(64),
            128,
            "1".repeat(64)
        ));

        mockMvc.perform(post("/api/v1/predictions/{id}/feedback", prediction.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correct\":true}"))
            .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/predictions/{id}/feedback", prediction.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correct\":true}"))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        assertEquals(Boolean.TRUE, predictions.findById(prediction.getId()).orElseThrow().getFeedbackCorrect());
    }

    @Test
    void overviewAndStatisticsEndpointsReturnPersistedData() throws Exception {
        ModelVersion model = modelVersions.findFirstByActiveTrue().orElseThrow();
        predictions.save(new Prediction(
            model,
            LocalDateTime.now(ZoneOffset.UTC),
            new BigDecimal("0.75000"),
            Verdict.Cat,
            new BigDecimal("0.75000"),
            125,
            "0".repeat(64),
            128,
            null
        ));

        mockMvc.perform(get("/api/v1/predictions").param("page", "0").param("size", "10")
                .param("verdict", "Cat"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].verdict").value("Cat"));

        mockMvc.perform(get("/api/v1/stats/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.verdictCounts.Cat").value(1))
            .andExpect(jsonPath("$.averageResponseTimeMs").value(125));

        mockMvc.perform(get("/api/v1/stats/daily").param("days", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].uploads").value(1));

        mockMvc.perform(get("/api/v1/stats/confidence"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(10))
            .andExpect(jsonPath("$[7].count").value(1));

        mockMvc.perform(get("/api/v1/model"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.version").value("cnn-v2"))
            .andExpect(jsonPath("$.macroF1").value(0.66));

        mockMvc.perform(get("/actuator/health/liveness"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }
}
