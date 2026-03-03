package com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "users")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserEntity implements Persistable<String> {

    @Id
    private String id;

    @Column("username")
    private String username;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Transient
    @Builder.Default                // ← respeta el valor default con @Builder
    private boolean newEntity = true;

    @Override
    public boolean isNew() {
        return newEntity;
    }
}
