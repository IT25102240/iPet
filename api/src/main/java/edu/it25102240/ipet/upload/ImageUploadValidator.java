package edu.it25102240.ipet.upload;

import edu.it25102240.ipet.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

@Component
public class ImageUploadValidator {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int MAX_SIDE = 2000;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");

    public ValidatedImage validate(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported image type",
                "Upload a JPEG or PNG image.");
        }
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Empty image", "The uploaded image is empty.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "Image too large",
                "The uploaded file exceeds the 2 MB limit.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid image",
                "The uploaded file could not be read.");
        }

        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (input == null) {
                throw invalidImage();
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw invalidImage();
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!matchesContentType(contentType, format)) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Image type mismatch",
                        "The image bytes do not match the declared content type.");
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > MAX_SIDE || height > MAX_SIDE) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid image dimensions",
                        "Image dimensions must be between 1 and 2000 pixels on each side.");
                }
                BufferedImage image = reader.read(0);
                if (image == null) {
                    throw invalidImage();
                }
                return new ValidatedImage(bytes, image);
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw invalidImage();
        }
    }

    private boolean matchesContentType(String contentType, String format) {
        return (contentType.equalsIgnoreCase("image/jpeg") && (format.equals("jpeg") || format.equals("jpg")))
            || (contentType.equalsIgnoreCase("image/png") && format.equals("png"));
    }

    private ApiException invalidImage() {
        return new ApiException(HttpStatus.BAD_REQUEST, "Invalid image",
            "The uploaded file could not be decoded as a supported image.");
    }
}
