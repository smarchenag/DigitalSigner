package com.digitalSigner.domain.service;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.UploadedFileEntity;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.UploadedFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static com.digitalSigner.util.SecurityUtils.getCurrentUserId;
import static com.digitalSigner.util.SecurityUtils.getCurrentUsername;

@Service
@RequiredArgsConstructor
public class FileService {

    private final UploadedFileRepository uploadedFileRepository;
    private final StorageService storageService;
    private final UserService userService;

    public Mono<UploadedFileEntity> saveFile(FilePart filePart) {
        return getCurrentUserId()
                .flatMap(userId -> getCurrentUsername()
                        .flatMap(username -> userService.findUserOrCreate(userId,username)
                                .flatMap(user -> storageService.saveFile(filePart)
                                        .flatMap(storagePath -> uploadedFileRepository.save(UploadedFileEntity.builder()
                                                .userId(userId)
                                                .originalName(filePart.filename())
                                                .storagePath(storagePath)
                                                .uploadedAt(LocalDateTime.now())
                                                .build()))))
                );
    }
}
