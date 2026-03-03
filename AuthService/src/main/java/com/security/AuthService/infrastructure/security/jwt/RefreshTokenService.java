package com.security.AuthService.infrastructure.security.jwt;

import com.security.AuthService.infrastructure.drivenadapters.r2dbc.entity.RefreshToken;
import com.security.AuthService.infrastructure.drivenadapters.r2dbc.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    @Value("${jwt.refresh-token-expiration}")
    private Long refreshTokenExpiration;

    public Mono<RefreshToken> save (String token, UUID userId) {
        RefreshToken rt = RefreshToken.builder()
                .userId(userId)
                .token(token)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration))
                .revoked(false)
                .build();
        return repository.save(rt);
    }

    public Mono<RefreshToken> validateAndGet(String token) {
        return repository.findByToken(token)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Refresh token not found")))
                .flatMap(rt -> {
                    if (rt.isRevoked()) return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Refresh token is revoked"));
                    if (rt.getExpiresAt().isBefore(LocalDateTime.now())) return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Refresh token is revoked"));
                    return Mono.just(rt);
                });
    }

    public Mono<Void> revoke(String token) {
        return repository.findByToken(token)
                .flatMap(rt -> {
                    rt.setRevoked(true);
                    return repository.save(rt);
                })
                .then();
    }

    public Mono<Void> revokeAllByUser(UUID userId) {
        return repository.deleteAllByUserId(userId);
    }
}
