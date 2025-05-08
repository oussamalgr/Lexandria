package be.esi.lexandria.model.login;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
/**
 * Utility class for handling password-related operations such as
 * generating salts, securely hashing passwords, and verifying hashed passwords.
 */
public class PasswordUtils {


    private static final int SALT_LENGTH = 16; // 128 bits
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 128;


    /**
     * Generates a cryptographically secure random salt and encodes it in Base64.
     *
     * @return A Base64-encoded string representing the salt.
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    /**
     * Decodes a Base64-encoded salt string into a byte array.
     *
     * @param salt The Base64-encoded salt string.
     * @return The salt as a byte array.
     */
    private static byte[] decodeSalt(String salt) {
        return Base64.getDecoder().decode(salt);
    }

    /**
     * Hashes a password using PBKDF2 with HmacSHA256, a given salt, a number of iterations, and a key length.
     *
     * @param password The plain-text password to hash.
     * @param salt The salt used for hashing, encoded in Base64.
     * @return The hashed password encoded in Base64.
     * @throws RuntimeException If an error occurs during hashing.
     */
    public static String hash(String password, String salt) {
        try {
            byte[] saltBytes = decodeSalt(salt);
            KeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashBytes = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du hachage du mot de passe", e);
        }
    }
    /**
     * Verifies whether a plain-text password matches a given hashed password using the same salt.
     *
     * @param password The plain-text password to verify.
     * @param hashedPassword The reference hashed password (Base64-encoded).
     * @param salt The salt used during hashing (Base64-encoded).
     * @return true if the password matches, false otherwise.
     */
    public static boolean verify(String password, String hashedPassword, String salt) {
        String hashedInput = hash(password, salt);
        return hashedInput.equals(hashedPassword);
    }
}
