package com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "key_pairs")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class KeyPairEntity {
    @Id
    private Long id;

    @Column("user_id")
    private String userId;

    @Column("key_pair_name")
    private String keyPairName;

    @Column("algorithm")
    private String algorithm;

    @Column("key_size")
    private String keySize;

    @Column("public_key")
    private String publicKey;

    @Column("private_key")
    private String privateKey;

    @Column("created_at")
    private LocalDateTime createdAt;
}
