package com.digitalSigner.infrastructure.entrypoints;

import com.digitalSigner.domain.service.FileService;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.UploadedFileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileService fileService;

    @PostMapping(value = "/upload" , consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<UploadedFileEntity> uploadFile(@RequestPart("file") FilePart file) {
        return fileService.saveFile(file);
    }
}
