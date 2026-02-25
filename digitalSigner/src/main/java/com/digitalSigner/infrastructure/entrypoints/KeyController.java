package com.digitalSigner.infrastructure.entrypoints;

import com.digitalSigner.domain.service.KeyPairService;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.KeyPairEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.security.NoSuchAlgorithmException;

@RestController
@Slf4j
@RequestMapping("/api/keys")
@RequiredArgsConstructor
public class KeyController {
    private final KeyPairService keyPairService;

    /**
     * Genera un par de claves RSA
     */
    @PostMapping("/generate/rsa")
    public Mono<KeyPairEntity> generateRSAKeys(@RequestParam(defaultValue = "2048") int keySize, @RequestParam String keyPairName)  {
        try {
            return keyPairService.generateKeyPair("RSA", keySize, keyPairName);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Genera un par de claves ECDSA
     */
    @PostMapping("/generate/ecdsa")
    public Mono<KeyPairEntity> generateECDSAKeys(@RequestParam(defaultValue = "secp256r1") String curve) {
        try {
            return keyPairService.generateKeyPair("ECDSA", 256, "MyFirstECDAKeyPair");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
