package com.security.AuthService.infrastructure.drivenadapters.r2dbc.repository;

import com.security.AuthService.infrastructure.drivenadapters.r2dbc.entity.User;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserRepository extends ReactiveCrudRepository<User, UUID> {

    Mono<User> findByEmail(String email);
    Mono<Boolean> existsByEmail(String email);
}
