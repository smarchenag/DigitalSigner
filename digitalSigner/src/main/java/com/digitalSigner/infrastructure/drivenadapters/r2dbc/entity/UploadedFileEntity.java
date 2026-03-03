package com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table(name = "uploaded_files")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UploadedFileEntity {
    @Id
    private Long id;

    @Column("user_id")
    private String userId;

    @Column("original_name")
    private String originalName;

    @Column("storage_path")
    private String storagePath;

    @Column("file_size")
    private Long fileSize;

    @Column("uploaded_at")
    private LocalDateTime uploadedAt;
}
