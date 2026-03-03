package com.digitalSigner.domain.service;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.UserEntity;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public Mono<UserEntity> findUserOrCreate(String userId, String username) {
        return userRepository.findById(userId)
                .switchIfEmpty(userRepository.save(UserEntity.builder()
                        .id(userId)
                        .username(username)   // ← se guarda al crear
                        .createdAt(LocalDateTime.now())
                        .newEntity(true)
                        .build()));
    }
}
