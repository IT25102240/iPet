package edu.it25102240.ipet.privacy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

@Component
public class ClientIdentityService {
    private final byte[] salt;

    public ClientIdentityService(@Value("${app.ip-hash-salt}") String salt) {
        if (salt.length() < 32) {
            throw new IllegalStateException("IP_HASH_SALT must contain at least 32 characters.");
        }
        this.salt = salt.getBytes(StandardCharsets.UTF_8);
    }

    public String hashAddress(String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("The client address is unavailable.");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(salt, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(address.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to hash the client address.", exception);
        }
    }
}
