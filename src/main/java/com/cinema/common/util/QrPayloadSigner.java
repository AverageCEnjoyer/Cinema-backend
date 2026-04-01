package com.cinema.common.util;

import com.cinema.common.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class QrPayloadSigner {

    private final String secret;

    public QrPayloadSigner(@Value("${app.qr-signing-secret}") String secret) {
        this.secret = secret;
    }

    public String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to sign QR payload", exception);
        }
    }

    public void verify(String payload, String signature) {
        if (!sign(payload).equals(signature)) {
            throw new UnauthorizedException("Invalid QR signature");
        }
    }
}
