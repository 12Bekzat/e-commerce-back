package com.ecommerce.ecommerce.auth;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final String secret;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs
    ) {
        this.secret = secret;
        this.expirationMs = expirationMs;
    }

    public String createToken(Long userId, String email, String role) {
        try {
            var header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
            var payload = "{"
                    + "\"sub\":\"" + escapeJson(String.valueOf(userId)) + "\","
                    + "\"email\":\"" + escapeJson(email) + "\","
                    + "\"role\":\"" + escapeJson(role) + "\","
                    + "\"exp\":" + Instant.now().plusMillis(expirationMs).getEpochSecond()
                    + "}";
            var unsigned = encodeJson(header) + "." + encodeJson(payload);
            return unsigned + "." + sign(unsigned);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to create JWT", exception);
        }
    }

    public JwtPrincipal parseToken(String token) {
        try {
            var parts = token.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid token format");
            }

            var unsigned = parts[0] + "." + parts[1];
            if (!constantTimeEquals(sign(unsigned), parts[2])) {
                throw new IllegalArgumentException("Invalid token signature");
            }

            var payload = new String(URL_DECODER.decode(parts[1]), StandardCharsets.UTF_8);
            var expiresAt = Long.parseLong(extractNumber(payload, "exp"));
            if (Instant.now().getEpochSecond() > expiresAt) {
                throw new IllegalArgumentException("JWT expired");
            }

            return new JwtPrincipal(
                    Long.valueOf(extractString(payload, "sub")),
                    extractString(payload, "email"),
                    extractString(payload, "role")
            );
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid JWT", exception);
        }
    }

    private String encodeJson(String value) {
        return URL_ENCODER.encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String value) throws Exception {
        var mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return URL_ENCODER.encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }

    private boolean constantTimeEquals(String left, String right) {
        if (left.length() != right.length()) {
            return false;
        }

        var result = 0;
        for (var index = 0; index < left.length(); index++) {
            result |= left.charAt(index) ^ right.charAt(index);
        }
        return result == 0;
    }

    private String extractString(String json, String field) {
        var marker = "\"" + field + "\":\"";
        var start = json.indexOf(marker);
        if (start < 0) {
            throw new IllegalArgumentException("Missing field " + field);
        }
        start += marker.length();
        var end = json.indexOf('"', start);
        if (end < 0) {
            throw new IllegalArgumentException("Invalid field " + field);
        }
        return json.substring(start, end).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private String extractNumber(String json, String field) {
        var marker = "\"" + field + "\":";
        var start = json.indexOf(marker);
        if (start < 0) {
            throw new IllegalArgumentException("Missing field " + field);
        }
        start += marker.length();
        var end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return json.substring(start, end);
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
