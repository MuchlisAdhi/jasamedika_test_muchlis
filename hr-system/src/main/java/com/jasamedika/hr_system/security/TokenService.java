package com.jasamedika.hr_system.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final SecretKeySpec keySpec;
    private final long tokenExpirationSeconds;

    public TokenService(
        @Value("${app.security.token-secret}") String secret,
        @Value("${app.security.token-expiration-seconds:86400}") long tokenExpirationSeconds
    ) {
        this.keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.tokenExpirationSeconds = tokenExpirationSeconds;
    }

    public String generateToken(String idUser) {
        long expiresAt = Instant.now().plusSeconds(tokenExpirationSeconds).getEpochSecond();
        String encodedUser = Base64.getUrlEncoder().withoutPadding().encodeToString(idUser.getBytes(StandardCharsets.UTF_8));
        String payload = encodedUser + "." + expiresAt;
        String signature = sign(payload);
        return payload + "." + signature;
    }

    public Optional<String> validateAndExtractUserId(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return Optional.empty();
            }

            String encodedUser = parts[0];
            long expiresAt = Long.parseLong(parts[1]);
            String signature = parts[2];

            String payload = encodedUser + "." + expiresAt;
            String expectedSignature = sign(payload);
            if (!MessageDigest.isEqual(signature.getBytes(StandardCharsets.UTF_8), expectedSignature.getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            if (Instant.now().getEpochSecond() > expiresAt) {
                return Optional.empty();
            }

            byte[] userBytes = Base64.getUrlDecoder().decode(encodedUser);
            return Optional.of(new String(userBytes, StandardCharsets.UTF_8));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(keySpec);
            byte[] signed = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signed);
        } catch (Exception ex) {
            throw new IllegalStateException("Gagal membuat signature token", ex);
        }
    }
}
