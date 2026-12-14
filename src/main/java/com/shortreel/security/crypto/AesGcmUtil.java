package com.shortreel.security.crypto;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES-GCM helpers for the per-request session key.
 *
 * Design note: the researched client used AES-128-ECB for this step, which is
 * authenticated by nothing but an MD5 digest wrapped around it. We use AES-GCM
 * here instead (authenticated encryption, random nonce per call) — same role
 * in the handshake (protect a short-lived random session key / canonical
 * string), stronger construction. This is a deliberate improvement, not a
 * byte-for-byte reproduction.
 */
public final class AesGcmUtil {

    private static final int KEY_LENGTH_BYTES = 16; // AES-128
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;
    private static final String SESSION_KEY_ALPHABET =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    private static final SecureRandom RANDOM = new SecureRandom();

    private AesGcmUtil() {
    }

    /** Generates a fresh random per-request session key, same shape as the researched client's (16 printable chars). */
    public static String generateSessionKey() {
        StringBuilder sb = new StringBuilder(KEY_LENGTH_BYTES);
        for (int i = 0; i < KEY_LENGTH_BYTES; i++) {
            sb.append(SESSION_KEY_ALPHABET.charAt(RANDOM.nextInt(SESSION_KEY_ALPHABET.length())));
        }
        return sb.toString();
    }

    public static String encrypt(String plaintext, String sessionKey) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            SecretKeySpec keySpec = new SecretKeySpec(sessionKey.getBytes("UTF-8"), "AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] cipherText = cipher.doFinal(plaintext.getBytes("UTF-8"));

            byte[] combined = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(cipherText, 0, combined, iv.length, cipherText.length);
            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new IllegalStateException("AES-GCM encrypt failed", e);
        }
    }

    public static String decrypt(String base64CipherText, String sessionKey) {
        try {
            byte[] combined = Base64.getDecoder().decode(base64CipherText);
            byte[] iv = new byte[GCM_IV_LENGTH];
            byte[] cipherText = new byte[combined.length - GCM_IV_LENGTH];
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH);
            System.arraycopy(combined, GCM_IV_LENGTH, cipherText, 0, cipherText.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            SecretKeySpec keySpec = new SecretKeySpec(sessionKey.getBytes("UTF-8"), "AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] plain = cipher.doFinal(cipherText);
            return new String(plain, "UTF-8");
        } catch (Exception e) {
            throw new IllegalStateException("AES-GCM decrypt failed", e);
        }
    }
}
