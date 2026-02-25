package com.digitalSigner.infrastructure.entrypoints;

import com.digitalSigner.domain.service.SignatureService;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.SignatureRecordEntity;
import com.digitalSigner.util.crypto.DigitalSignatureUtil;
import com.digitalSigner.util.crypto.KeyGeneratorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.security.KeyPair;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/api/signature")
@RequiredArgsConstructor
public class SignatureController {

    private final DigitalSignatureUtil digitalSignatureUtil;
    private final KeyGeneratorUtil  keyGeneratorUtil;
    private final SignatureService signatureService;

    /**
     * Endpoint para firmar un archivo con RSA
     */
    @PostMapping("/sign/rsa")
    public Mono<SignatureRecordEntity> signFileWithRSA (@RequestBody Map<String,String> request) {
        Long fileId = Long.valueOf(request.get("fileId"));
        Long keyPairId = Long.valueOf(request.get("keyPairId"));
        return signatureService.signAndSave(fileId,keyPairId);
    }

    /**
     * Endpoint simple para probar firma con texto
     */
    @PostMapping("/sign/text/rsa")
    public Mono<Map<String, String>> signTextWithRSA(@RequestBody Map<String, String> request) {
        return Mono.fromCallable(() -> {
            String text = request.get("text");
            log.info("Firmando texto: {}", text);

            KeyPair keyPair = keyGeneratorUtil.generateDefaultRSAKeyPair();
            byte[] signature = digitalSignatureUtil.signWithRSA(text.getBytes(), keyPair.getPrivate());

            Map<String, String> response = new HashMap<>();
            response.put("originalText", text);
            response.put("signature", Base64.getEncoder().encodeToString(signature));
            response.put("publicKey", Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));
            response.put("privateKey", Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()));

            return response;
        });
    }

    /**
     * Endpoint para verificar una firma RSA
     */
    @PostMapping("/verify/rsa")
    public Mono<Map<String, Object>> verifyRSASignature(@RequestBody Map<String, String> request) {
        return Mono.fromCallable(() -> {
            try {
                String text = request.get("text");
                byte[] signature = Base64.getDecoder().decode(request.get("signature"));
                byte[] publicKeyBytes = Base64.getDecoder().decode(request.get("publicKey"));

                // Reconstruimos la clave pública
                java.security.spec.X509EncodedKeySpec keySpec =
                        new java.security.spec.X509EncodedKeySpec(publicKeyBytes);
                java.security.KeyFactory keyFactory = java.security.KeyFactory.getInstance("RSA");
                java.security.PublicKey publicKey = keyFactory.generatePublic(keySpec);

                // Verificamos
                boolean isValid = digitalSignatureUtil.verifyRSASignature(
                        text.getBytes(),
                        signature,
                        publicKey
                );

                Map<String, Object> response = new HashMap<>();
                response.put("valid", isValid);
                response.put("message", isValid ? "Firma válida ✓" : "Firma inválida ✗");

                return response;

            } catch (Exception e) {
                log.error("Error verificando firma", e);
                Map<String, Object> response = new HashMap<>();
                response.put("valid", false);
                response.put("error", e.getMessage());
                return response;
            }
        });
    }
}
