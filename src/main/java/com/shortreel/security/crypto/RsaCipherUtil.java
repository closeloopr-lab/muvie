package com.shortreel.security.crypto;

import javax.crypto.Cipher;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

/** RSA/ECB/PKCS1Padding wrapper used only to transport the short-lived AES session key. */
public final class RsaCipherUtil {

    private static final String TRANSFORMATION = "RSA/ECB/PKCS1Padding";
    private static final int CHUNK_SIZE = 117; // max plaintext per 1024-bit-equivalent block w/ PKCS1 padding at 2048-bit key

    private RsaCipherUtil() {
    }

    public static String encrypt(String plaintext, PublicKey publicKey) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] input = plaintext.getBytes("UTF-8");
            byte[] out = chunkedTransform(cipher, input, 245); // 2048-bit key => ~245 bytes max per PKCS1 block
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("RSA encrypt failed", e);
        }
    }

    public static String decrypt(String base64Ciphertext, PrivateKey privateKey) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] input = Base64.getDecoder().decode(base64Ciphertext);
            byte[] out = chunkedTransform(cipher, input, 256); // 2048-bit key => 256-byte ciphertext blocks
            return new String(out, "UTF-8");
        } catch (Exception e) {
            throw new IllegalStateException("RSA decrypt failed", e);
        }
    }

    private static byte[] chunkedTransform(Cipher cipher, byte[] input, int blockSize) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        int offset = 0;
        while (offset < input.length) {
            int len = Math.min(blockSize, input.length - offset);
            out.write(cipher.doFinal(input, offset, len));
            offset += len;
        }
        return out.toByteArray();
    }
}
