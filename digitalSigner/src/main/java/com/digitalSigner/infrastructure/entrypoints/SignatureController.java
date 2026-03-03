package com.digitalSigner.infrastructure.entrypoints;

import com.digitalSigner.domain.service.SignatureService;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.SignatureRecordEntity;
import com.digitalSigner.util.crypto.DigitalSignatureUtil;
import com.digitalSigner.util.crypto.KeyGeneratorUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/api/signature")
@RequiredArgsConstructor
public class SignatureController {

    private final DigitalSignatureUtil digitalSignatureUtil;
    private final KeyGeneratorUtil  keyGeneratorUtil;
    private final SignatureService signatureService;

    /**
     * Endpoint para firmar un archivo con RSA
     */
    @PostMapping("/sign/rsa")
    public Mono<SignatureRecordEntity> signFileWithRSA (@RequestBody Map<String,String> request) {
        Long fileId = Long.valueOf(request.get("fileId"));
        Long keyPairId = Long.valueOf(request.get("keyPairId"));
        return signatureService.signAndSave(fileId,keyPairId);
    }

    /**
     * Endpoint para verificar una firma RSA
     */
    @PostMapping("/verify/rsa")
    public Mono<Map<String, Object>> verifyRSASignature(@RequestParam("signatureId") Long signatureId) {
        return signatureService.verifySignature(signatureId);
    }
}
