package com.security.AuthService.infrastructure.drivenadapters.r2dbc.repository;

import com.security.AuthService.infrastructure.drivenadapters.r2dbc.entity.RefreshToken;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface RefreshTokenRepository extends ReactiveCrudRepository<RefreshToken, UUID> {
    Mono<RefreshToken> findByToken(String token);
    Mono<Void> deleteAllByUserId(UUID userId);  // para logout
}
