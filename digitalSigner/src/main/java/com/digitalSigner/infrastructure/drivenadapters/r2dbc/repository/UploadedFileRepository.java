package com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.UploadedFileEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface UploadedFileRepository extends ReactiveCrudRepository<UploadedFileEntity,Long> {
}
