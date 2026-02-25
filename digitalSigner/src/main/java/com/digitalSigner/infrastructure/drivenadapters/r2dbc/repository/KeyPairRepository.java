package com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.KeyPairEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface KeyPairRepository extends ReactiveCrudRepository<KeyPairEntity, Long> {
}
