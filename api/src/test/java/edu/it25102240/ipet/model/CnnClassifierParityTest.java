package edu.it25102240.ipet.model;

import ai.onnxruntime.OrtException;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.core.io.ClassPathResource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CnnClassifierParityTest {
    private static CnnClassifier classifier;
    private static List<ParityCase> cases;

    @BeforeAll
    static void setUp() throws IOException, OrtException {
        classifier = new CnnClassifier(new ClassPathResource("model/cnn.onnx"));
        cases = new ObjectMapper().readValue(
            new ClassPathResource("parity/parity.json").getInputStream(),
            new TypeReference<>() {
            }
        );
    }

    @AfterAll
    static void tearDown() throws OrtException {
        if (classifier != null) {
            classifier.close();
        }
    }

    @Test
    void matchesKerasProbabilitiesForAllParityImages() {
        List<Executable> checks = cases.stream().map(item -> (Executable) () -> {
            BufferedImage image = ImageIO.read(new ClassPathResource("parity/" + item.file()).getInputStream());
            assertEquals(item.pDog(), classifier.pDog(image), 0.02, item.file());
        }).toList();
        assertAll("Keras probability parity", checks);
    }

    private record ParityCase(String file, String label, @JsonProperty("p_dog") double pDog) {
    }
}
