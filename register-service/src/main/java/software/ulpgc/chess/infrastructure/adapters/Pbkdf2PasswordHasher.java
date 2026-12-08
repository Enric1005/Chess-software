package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.PasswordHasher;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final String algorithm = "PBKDF2WithHmacSHA256";
    private static final String separator = ":";
    private static final int currentIterations = 600_000;
    private static final int saltBytes = 16;
    private static final int keyBits = 256;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String hash(String password) {
        byte[] salt = newSalt();
        byte[] key = keyOf(password, salt, currentIterations);
        return String.join(separator, String.valueOf(currentIterations), encode(salt), encode(key));
    }

    @Override
    public boolean matches(String password, String hash) {
        String[] parts = hash.split(separator);
        byte[] key = keyOf(password, decode(parts[1]), Integer.parseInt(parts[0]));
        return MessageDigest.isEqual(key, decode(parts[2]));
    }

    private byte[] newSalt() {
        byte[] salt = new byte[saltBytes];
        random.nextBytes(salt);
        return salt;
    }

    private byte[] keyOf(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec specification = new PBEKeySpec(password.toCharArray(), salt, iterations, keyBits);
            return SecretKeyFactory.getInstance(algorithm).generateSecret(specification).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password hashing error", exception);
        }
    }

    private String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private byte[] decode(String text) {
        return Base64.getDecoder().decode(text);
    }
}
