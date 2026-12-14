package com.shortreel.security;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

/**
 * Standalone utility — NOT part of the running application — to generate a
 * fresh, project-owned RSA keypair for production use.
 *
 * Run it once per deployment environment:
 *   mvn compile exec:java -Dexec.mainClass=com.shortreel.security.SigningKeyGenerator
 *
 * Paste the printed values into environment variables / your secrets
 * manager as shortreel.security.rsa-public-key / rsa-private-key (see
 * application.yml and RsaKeyPairProvider). Never commit real output of this
 * tool to source control.
 */
public final class SigningKeyGenerator {

    private SigningKeyGenerator() {
    }

    public static void main(String[] args) throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        KeyPair kp = gen.generateKeyPair();

        System.out.println("# Fresh RSA-2048 keypair for this deployment. Store these as secrets, not in git.");
        System.out.println("SHORTREEL_RSA_PUBLIC_KEY=" + Base64.getEncoder().encodeToString(kp.getPublic().getEncoded()));
        System.out.println("SHORTREEL_RSA_PRIVATE_KEY=" + Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded()));
    }
}
