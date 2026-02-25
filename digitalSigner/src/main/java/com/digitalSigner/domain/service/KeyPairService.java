package com.digitalSigner.domain.service;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.KeyPairEntity;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.KeyPairRepository;
import com.digitalSigner.util.crypto.KeyGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.security.Key;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class KeyPairService {

    private final KeyPairRepository keyPairRepository;
    private final KeyGeneratorUtil keyGeneratorUtil;

    public Mono<KeyPairEntity> generateKeyPair(String algorithm, int keySize, String keyPairName) throws NoSuchAlgorithmException {
        // Implement key pair generation logic here
        // For example, you can use Java's KeyPairGenerator to create a key pair
        // and then return a Mono<KeyPairEntity> with the generated keys and metadata
        KeyPair keyPair;
        if (algorithm.equals("RSA")){
            keyPair = keyGeneratorUtil.generateRSAKeyPair(keySize);
        } else {
            keyPair = keyGeneratorUtil.generateDefaultECDSAKeyPair();
        }



        String  publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        String  privateKey = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

        KeyPairEntity keyPairEntity = KeyPairEntity.builder()
                .createdAt(LocalDateTime.now())
                .keyPairName(keyPairName)
                .algorithm(algorithm)
                .keySize(String.valueOf(keySize))
                .publicKey(publicKey)
                .privateKey(privateKey)
                .build();

        return keyPairRepository.save(keyPairEntity);
    }
}
