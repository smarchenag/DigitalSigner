package com.digitalSigner.domain.service;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.UploadedFileEntity;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.UploadedFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FileService {

    private final UploadedFileRepository uploadedFileRepository;
    private final StorageService storageService;

    public Mono<UploadedFileEntity> saveFile(FilePart filePart) {
        return storageService.saveFile(filePart)
                .flatMap(storagePath -> uploadedFileRepository.save(UploadedFileEntity.builder()
                                .originalName(filePart.filename())
                                .storagePath(storagePath)
                                .uploadedAt(LocalDateTime.now())
                                .fileSize(filePart.headers().getContentLength())
                        .build()));
    }

}
