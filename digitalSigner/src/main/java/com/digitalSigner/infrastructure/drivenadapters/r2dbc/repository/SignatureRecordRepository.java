package com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.SignatureRecordEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface SignatureRecordRepository extends ReactiveCrudRepository<SignatureRecordEntity,Long> {
}
