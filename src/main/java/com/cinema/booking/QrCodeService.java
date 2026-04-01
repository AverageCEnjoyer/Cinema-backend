package com.cinema.booking;

import com.cinema.common.util.QrPayloadSigner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QrCodeService {

    private final ObjectMapper objectMapper;
    private final QrPayloadSigner signer;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public String generate(Booking booking) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "bookingId", booking.getId(),
                    "showingId", booking.getShowing().getId(),
                    "userId", booking.getUser().getId(),
                    "issuedAt", OffsetDateTime.now().toString()
            ));
            String content = objectMapper.writeValueAsString(Map.of(
                    "payload", payload,
                    "signature", signer.sign(payload)
            ));
            QRCodeWriter writer = new QRCodeWriter();
            BufferedImage image = MatrixToImageWriter.toBufferedImage(writer.encode(content, BarcodeFormat.QR_CODE, 300, 300));
            Path directory = Path.of(uploadDir);
            Files.createDirectories(directory);
            Path target = directory.resolve("booking-" + booking.getId() + ".png");
            ImageIO.write(image, "PNG", target.toFile());
            return target.toString().replace("\\", "/");
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to generate QR code", exception);
        }
    }

    public JsonNode decode(String base64Image) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64Image);
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
            String text = new MultiFormatReader().decode(bitmap).getText();
            JsonNode node = objectMapper.readTree(text);
            signer.verify(node.get("payload").asText(), node.get("signature").asText());
            return objectMapper.readTree(node.get("payload").asText());
        } catch (Exception exception) {
            throw new IllegalStateException("Invalid QR code", exception);
        }
    }

    public String asBase64(Path path) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            BufferedImage image = ImageIO.read(path.toFile());
            ImageIO.write(image, "PNG", output);
            return Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to encode QR image", exception);
        }
    }
}
