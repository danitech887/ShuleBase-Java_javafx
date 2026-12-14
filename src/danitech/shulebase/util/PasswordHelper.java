package danitech.shulebase.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Password hashing and verification compatible with Django's {@code pbkdf2_sha256} and {@code md5} hashers.
 */
public final class PasswordHelper {
    private static final int PBKDF2_ITERATIONS = 600_000;
    private static final String SALT_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHelper() {}

    public static String hashPbkdf2(String rawPassword) {
        String salt = randomSalt(22);
        byte[] derived = pbkdf2(rawPassword, salt, PBKDF2_ITERATIONS);
        String encoded = Base64.getEncoder().encodeToString(derived);
        return "pbkdf2_sha256$" + PBKDF2_ITERATIONS + "$" + salt + "$" + encoded;
    }

    public static String hashMd5Django(String rawPassword) {
        String salt = randomSalt(12);
        String digest = md5Hex(salt + rawPassword);
        return "md5$" + salt + "$" + digest;
    }

    public static boolean verify(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null || encodedPassword.isEmpty()) {
            return false;
        }
        if (encodedPassword.startsWith("pbkdf2_sha256$")) {
            String[] parts = encodedPassword.split("\\$", 4);
            if (parts.length != 4) return false;
            try {
                int iterations = Integer.parseInt(parts[1]);
                String salt = parts[2];
                byte[] expected = Base64.getDecoder().decode(parts[3]);
                byte[] actual = pbkdf2(rawPassword, salt, iterations);
                return MessageDigest.isEqual(expected, actual);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        if (encodedPassword.startsWith("md5$")) {
            String[] parts = encodedPassword.split("\\$", 3);
            if (parts.length != 3) return false;
            String salt = parts[1];
            String actualHex = md5Hex(salt + rawPassword);
            return MessageDigest.isEqual(
                    parts[2].getBytes(StandardCharsets.UTF_8),
                    actualHex.getBytes(StandardCharsets.UTF_8)
            );
        }
        return rawPassword.equals(encodedPassword);
    }

    private static byte[] pbkdf2(String password, String salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt.getBytes(StandardCharsets.UTF_8),
                    iterations,
                    256
            );
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2WithHmacSHA256 unavailable", e);
        }
    }

    private static String md5Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 unavailable", e);
        }
    }

    private static String randomSalt(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(SALT_CHARS.charAt(RANDOM.nextInt(SALT_CHARS.length())));
        }
        return sb.toString();
    }
}
