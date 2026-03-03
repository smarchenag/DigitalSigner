package com.security.AuthService.infrastructure.drivenadapters.r2dbc.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@Table("users")
public class User {
    @Id
    private UUID id;
    private String email;
    private String password;
    private String roles;
    private boolean enabled;
    private LocalDateTime createdAt;
}
