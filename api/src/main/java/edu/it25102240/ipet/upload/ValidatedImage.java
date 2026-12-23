package edu.it25102240.ipet.upload;

import java.awt.image.BufferedImage;

public record ValidatedImage(byte[] bytes, BufferedImage image) {
}
