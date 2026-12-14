package com.shortreel.security.crypto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Holds this service's own RSA keypair, used to protect the per-request AES
 * session key during the handshake.
 *
 * IMPORTANT: this keypair is generated fresh for this project (see
 * {@link SigningKeyGenerator}) and is entirely independent of any key
 * material found in the researched app. Nothing here is copied from, or
 * interoperable with, the original app's servers.
 *
 * In production, supply shortreel.security.rsa-public-key / rsa-private-key
 * via environment variables or a secrets manager (base64 DER, as produced by
 * SigningKeyGenerator) rather than relying on the generate-on-boot fallback
 * below, so the keypair is stable across restarts and across instances.
 */
@Component
public class RsaKeyPairProvider {

    private final PublicKey publicKey;
    private final PrivateKey privateKey;

    public RsaKeyPairProvider(
            @Value("${shortreel.security.rsa-public-key:}") String publicKeyBase64,
            @Value("${shortreel.security.rsa-private-key:}") String privateKeyBase64) {
        try {
            if (publicKeyBase64 != null && !publicKeyBase64.isBlank()
                    && privateKeyBase64 != null && !privateKeyBase64.isBlank()) {
                KeyFactory kf = KeyFactory.getInstance("RSA");
                this.publicKey = kf.generatePublic(
                        new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)));
                this.privateKey = kf.generatePrivate(
                        new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyBase64)));
            } else {
                // Dev/demo fallback only: generates a throwaway keypair on every boot.
                // Fine for local testing; real deployments must pin a persistent keypair
                // via config, or every restart invalidates every client's cached public key.
                KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
                gen.initialize(2048);
                KeyPair kp = gen.generateKeyPair();
                this.publicKey = kp.getPublic();
                this.privateKey = kp.getPrivate();
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize RSA keypair", e);
        }
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public String getPublicKeyBase64() {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }
}
