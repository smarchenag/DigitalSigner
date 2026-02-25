package com.digitalSigner.util.crypto;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.*;

@Component
@Slf4j
public class DigitalSignatureUtil {

    /**
     * Firma datos usando RSA con SHA-256
     *
     * @param data Datos a firmar
     * @param privateKey Clave privada para firmar
     * @return Firma digital en bytes
     */
    public byte[] signWithRSA(byte[] data, PrivateKey privateKey) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        log.info("Firmando datos con RSA-SHA256");

        // Signature es la clase que realiza la firma digital
        Signature signature = Signature.getInstance("SHA256withRSA");

        // Inicializar con la clave privada
        signature.initSign(privateKey);

        // Datos a firmar
        signature.update(data);

        // Generar firma
        byte[] digitalSignature = signature.sign();

        log.info("Firma digital generada: {} bytes", digitalSignature.length);
        return digitalSignature;
    }

    /**
     * Verifica una firma RSA
     *
     * @param data Datos originales
     * @param signatureBytes Firma a verificar
     * @param publicKey Clave pública para verificar
     * @return true si la firma es válida
     */
    public boolean verifyRSASignature(byte[] data, byte[] signatureBytes, PublicKey publicKey) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        log.info("Firmando datos con RSA-SHA256");
        Signature signature = Signature.getInstance("SHA256withRSA");

        // inicializar firma con llave publica
        signature.initVerify(publicKey);

        // pasar datos originales
        signature.update(data);

        // verificar firma
        boolean isValid = signature.verify(signatureBytes);

        log.info("Firma válida: {}", isValid);
        return isValid;
    }

    /**
     * Calcula el hash SHA-256 de los datos
     *
     * @param data Datos a hashear
     * @return Hash SHA-256
     */
    public byte[] calculateSHA256(byte[] data) throws NoSuchAlgorithmException {
        log.info("Calculando hash SHA-256 de {} bytes", data.length);
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] hash = messageDigest.digest(data);

        log.debug("Hash calculado: {} bytes", hash.length);
        return hash;
    }
}
