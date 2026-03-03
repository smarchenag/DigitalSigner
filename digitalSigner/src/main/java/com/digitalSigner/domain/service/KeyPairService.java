package com.digitalSigner.domain.service;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.KeyPairEntity;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.KeyPairRepository;
import com.digitalSigner.util.crypto.KeyGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.security.KeyPair;
import java.time.LocalDateTime;
import java.util.Base64;

import static com.digitalSigner.util.SecurityUtils.getCurrentUserId;
import static com.digitalSigner.util.SecurityUtils.getCurrentUsername;

@Service
@RequiredArgsConstructor
public class KeyPairService {

    private final KeyPairRepository keyPairRepository;
    private final KeyGeneratorUtil keyGeneratorUtil;
    private final UserService userService;

    public Mono<KeyPairEntity> generateKeyPair(String algorithm, int keySize, String keyPairName) {
        return getCurrentUserId()
                .flatMap(userId -> getCurrentUsername()
                        .flatMap(username -> userService.findUserOrCreate(userId,username)
                                .flatMap(user -> Mono.fromCallable( () -> {
                                    KeyPair keyPair = keyGeneratorUtil.generateRSAKeyPair(keySize);
                                    String publicKey  = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
                                    String privateKey = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
                                    return KeyPairEntity.builder()
                                            .userId(userId)
                                            .keyPairName(keyPairName)
                                            .algorithm(algorithm)
                                            .keySize(String.valueOf(keySize))
                                            .publicKey(publicKey)
                                            .privateKey(privateKey)
                                            .createdAt(LocalDateTime.now())
                                            .build();
                                } ))
                                .flatMap(keyPairRepository::save)
                        )
                );
    }
}
