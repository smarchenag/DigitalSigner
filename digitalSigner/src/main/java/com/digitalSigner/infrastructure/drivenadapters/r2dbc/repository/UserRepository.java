package com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.UserEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface UserRepository extends ReactiveCrudRepository<UserEntity,String> {
}
