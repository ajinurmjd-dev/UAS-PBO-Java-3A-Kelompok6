package com.ecopoint.dbs.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility keamanan password admin menggunakan PBKDF2WithHmacSHA256 + random salt.
 */
public final class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hashPassword(String plain) {
        if (plain == null || plain.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        char[] chars = plain.toCharArray();
        try {
            byte[] hash = deriveKey(chars, salt);
            return Base64.getEncoder().encodeToString(salt)
                    + ":"
                    + Base64.getEncoder().encodeToString(hash);
        } finally {
            java.util.Arrays.fill(chars, '\0');
        }
    }

    public static boolean verifyPassword(String plain, String stored) {
        if (plain == null) {
            return false;
        }
        char[] chars = plain.toCharArray();
        try {
            return verifyPassword(chars, stored);
        } finally {
            java.util.Arrays.fill(chars, '\0');
        }
    }

    public static boolean verifyPassword(char[] plain, String stored) {
        if (plain == null || plain.length == 0 || stored == null || !stored.contains(":")) {
            return false;
        }
        try {
            String[] parts = stored.split(":", 2);
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
            if (salt.length != SALT_BYTES || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }
            byte[] actualHash = deriveKey(plain, salt);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] deriveKey(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Gagal memproses hash password.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
