package com.digitalSigner.util.crypto;

import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import java.security.*;
import java.security.spec.ECGenParameterSpec;

@Component
@Slf4j
public class KeyGeneratorUtil {

    static {
        Security.addProvider(new BouncyCastleProvider());
        log.info("Bouncy Castle provider has been initialized");
    }

    public KeyPair generateRSAKeyPair(int keySize) throws NoSuchAlgorithmException {
        log.info("Generating RSA keypair with size " + keySize);
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(keySize, new SecureRandom());
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        log.info("Par de claves RSA generado exitosamente");
        log.debug("Clave pública: {}", keyPair.getPublic().getFormat());
        log.debug("Clave privada: {}", keyPair.getPrivate().getFormat());
        return keyPair;
    }

    public KeyPair generateECDSAKeyPair(String curveName) throws NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        log.info("Generando par de claves ECDSA con curva {}", curveName);
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("EC", new BouncyCastleProvider());

        ECGenParameterSpec ecGenParameterSpec = new ECGenParameterSpec(curveName);
        keyPairGenerator.initialize(ecGenParameterSpec, new SecureRandom());

        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        log.info("Par de claves ECDSA generado exitosamente");

        return keyPair;
    }

    public KeyPair generateDefaultRSAKeyPair() {
        try {
            return generateRSAKeyPair(2048);
        } catch (NoSuchAlgorithmException e) {
            log.error("Error generando claves RSA por defecto", e);
            throw new RuntimeException("Error generando claves RSA", e);
        }
    }

    public KeyPair generateDefaultECDSAKeyPair() {
        try {
            return generateECDSAKeyPair("secp256r1");
        } catch (NoSuchAlgorithmException | InvalidAlgorithmParameterException e) {
            log.error("Error generando claves ECDSA por defecto", e);
            throw new RuntimeException("Error generando claves ECDSA", e);
        }
    }
}
