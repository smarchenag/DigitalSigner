package com.digitalSigner.domain.service;

import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

public interface StorageService {

    Mono<byte[]> readFile (String storagePath);
    Mono<String> saveFile(FilePart filePart);
}
