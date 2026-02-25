package com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "signature_records")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SignatureRecordEntity {
    @Id
    private Long id;

    @Column("file_id")
    private Long fileId;

    @Column("key_pair_id")
    private Long keyPairId;

    @Column("algorithm")
    private String algorithm;

    @Column("file_hash")
    private String fileHash;

    @Column("signature")
    private String signature;

    @Column("created_at")
    private LocalDateTime createdAt;
}
