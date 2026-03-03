package com.digitalSigner.domain.service;

import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.KeyPairEntity;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.entity.SignatureRecordEntity;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.KeyPairRepository;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.SignatureRecordRepository;
import com.digitalSigner.infrastructure.drivenadapters.r2dbc.repository.UploadedFileRepository;
import com.digitalSigner.util.crypto.DigitalSignatureUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SignatureService {
    private final KeyPairRepository keyPairRepository;
    private final DigitalSignatureUtil digitalSignatureUtil;
    private final SignatureRecordRepository signatureRecordRepository;
    private final UploadedFileRepository uploadedFileRepository;
    private final StorageService storageService;

    public Mono<SignatureRecordEntity> signAndSave (Long fileId, Long keyPairId){
        return uploadedFileRepository.findById(fileId)
                .flatMap(file -> storageService.readFile(file.getStoragePath())
                        .zipWith(keyPairRepository.findById(keyPairId))
                ).flatMap(tuple -> Mono.fromCallable(() -> {
                    byte[] fileContent = tuple.getT1();              // el byte[]
                    KeyPairEntity kp   = tuple.getT2();              // el KeyPairEntity

                    // 1. Reconstruir clave privada
                    byte[] privateKeyBytes = Base64.getDecoder().decode(kp.getPrivateKey());
                    PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
                    String keyFactoryAlgorithm = kp.getAlgorithm().equals("ECDSA") ? "EC" : kp.getAlgorithm();
                    PrivateKey privateKey = KeyFactory.getInstance(keyFactoryAlgorithm).generatePrivate(keySpec);

                    // 2. Firmar
                    byte[] signature = digitalSignatureUtil.signWithRSA(fileContent, privateKey);

                    // 3. Hash
                    byte[] hash = digitalSignatureUtil.calculateSHA256(fileContent);

                    // 4. Construir entidad
                    return SignatureRecordEntity.builder()
                            .fileId(fileId)
                            .keyPairId(keyPairId)
                            .algorithm(kp.getAlgorithm())
                            .signature(Base64.getEncoder().encodeToString(signature))
                            .fileHash(Base64.getEncoder().encodeToString(hash))
                            .createdAt(LocalDateTime.now())
                            .build();
                }))
                .flatMap(signatureRecordRepository::save);
    }

    public Mono<Map<String,Object>> verifySignature (Long signatureId) {
        return signatureRecordRepository.findById(signatureId)
                .flatMap(signature -> uploadedFileRepository.findById(signature.getFileId())
                            .flatMap(uploadedFile -> storageService.readFile(uploadedFile.getStoragePath()))
                            .zipWith(keyPairRepository.findById(signature.getKeyPairId()))
                            .flatMap(tuple -> Mono.fromCallable(() -> {
                                byte[] fileContent = tuple.getT1();              // el byte[]
                                KeyPairEntity kp   = tuple.getT2();              // el KeyPairEntity

                                //Reconstruir clave publica
                                byte[] publicKeyBytes = Base64.getDecoder().decode(kp.getPublicKey());
                                X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
                                String keyFactoryAlgorithm = kp.getAlgorithm().equals("ECDSA") ? "EC" : kp.getAlgorithm();
                                PublicKey publicKey = KeyFactory.getInstance(keyFactoryAlgorithm).generatePublic(keySpec);

                                // Decodificar firma
                                byte[] signatureBytes = Base64.getDecoder().decode(signature.getSignature());

                                //Valido la firma
                                boolean isValid = digitalSignatureUtil.verifyRSASignature(fileContent,signatureBytes,publicKey);

                                // Mapeo la respuesta
                                Map<String, Object> response = new HashMap<>();
                                response.put("valid", isValid);
                                response.put("message", isValid ? "Firma válida ✓" : "Firma inválida ✗");
                                response.put("algorithm", signature.getAlgorithm());
                                response.put("fileHash", signature.getFileHash());
                                response.put("signedAt", signature.getCreatedAt());

                                return response;
                            }))
                );
    }
}
