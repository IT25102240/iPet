package edu.it25102240.ipet.model;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Set;

@Component
public class CnnClassifier {
    private static final int INPUT_SIZE = 128;
    private final OrtEnvironment environment;
    private final OrtSession session;
    private final String inputName;

    public CnnClassifier(@Value("classpath:model/cnn.onnx") Resource model) throws IOException, OrtException {
        environment = OrtEnvironment.getEnvironment();
        OrtSession loadedSession;
        try (OrtSession.SessionOptions options = new OrtSession.SessionOptions()) {
            loadedSession = environment.createSession(model.getContentAsByteArray(), options);
        }
        Set<String> inputNames = loadedSession.getInputNames();
        if (inputNames.size() != 1) {
            loadedSession.close();
            throw new IllegalStateException("The CNN must expose exactly one input tensor.");
        }
        session = loadedSession;
        inputName = inputNames.iterator().next();
    }

    public float pDog(BufferedImage source) throws OrtException {
        float[][][][] input = new float[1][INPUT_SIZE][INPUT_SIZE][3];
        int width = source.getWidth();
        int height = source.getHeight();
        for (int y = 0; y < INPUT_SIZE; y++) {
            int sourceY = Math.min(height - 1, (int) Math.floor((y + 0.5) * height / INPUT_SIZE));
            for (int x = 0; x < INPUT_SIZE; x++) {
                int sourceX = Math.min(width - 1, (int) Math.floor((x + 0.5) * width / INPUT_SIZE));
                int rgb = source.getRGB(sourceX, sourceY);
                input[0][y][x][0] = ((rgb >> 16) & 0xFF) / 255.0f;
                input[0][y][x][1] = ((rgb >> 8) & 0xFF) / 255.0f;
                input[0][y][x][2] = (rgb & 0xFF) / 255.0f;
            }
        }

        try (OnnxTensor tensor = OnnxTensor.createTensor(environment, input);
             OrtSession.Result result = session.run(Map.of(inputName, tensor))) {
            float probability = ((float[][]) result.get(0).getValue())[0][0];
            if (!Float.isFinite(probability) || probability < 0 || probability > 1) {
                throw new OrtException("Model returned a probability outside [0, 1].");
            }
            return probability;
        }
    }

    @PreDestroy
    public void close() throws OrtException {
        session.close();
    }
}
