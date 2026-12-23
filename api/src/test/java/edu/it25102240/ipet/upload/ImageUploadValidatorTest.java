package edu.it25102240.ipet.upload;

import edu.it25102240.ipet.error.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImageUploadValidatorTest {
    private final ImageUploadValidator validator = new ImageUploadValidator();

    @Test
    void rejectsImagesOver2000PixelsBeforeDecodingThem() throws Exception {
        BufferedImage oversized = new BufferedImage(2001, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(oversized, "png", bytes);
        MockMultipartFile file = new MockMultipartFile("image", "large.png", "image/png", bytes.toByteArray());

        ApiException error = assertThrows(ApiException.class, () -> validator.validate(file));

        assertEquals(400, error.getStatus().value());
    }

    @Test
    void rejectsContentTypeThatDoesNotMatchImageBytes() throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        MockMultipartFile file = new MockMultipartFile("image", "image.jpg", "image/jpeg", bytes.toByteArray());

        ApiException error = assertThrows(ApiException.class, () -> validator.validate(file));

        assertEquals(400, error.getStatus().value());
    }
}
