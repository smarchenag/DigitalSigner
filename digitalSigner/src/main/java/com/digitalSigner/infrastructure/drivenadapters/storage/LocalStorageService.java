package com.digitalSigner.infrastructure.drivenadapters.storage;

import com.digitalSigner.domain.service.StorageService;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class LocalStorageService implements StorageService {

    private static final String UPLOAD_DIR = "uploads";

    @Override
    public Mono<byte[]> readFile(String storagePath) {
        return Mono.fromCallable(() ->
           Files.readAllBytes(Paths.get(storagePath))
        );
    }

    @Override
    public Mono<String> saveFile(FilePart filePart) {
        return Mono.fromCallable(() -> {
                    Path uploadPath = Paths.get(UPLOAD_DIR);
                    if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
                    return uploadPath;
                })
                .flatMap(uploadPath -> {
                    Path filePath = uploadPath.resolve(filePart.filename());
                    return filePart.transferTo(filePath)
                            .thenReturn(filePath.toString().replace("\\","/")); // Retorna la ruta como String
                });
    }
}
