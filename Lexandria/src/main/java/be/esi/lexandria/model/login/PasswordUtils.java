package be.esi.lexandria.model.login;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class PasswordUtils {


    private static final int SALT_LENGTH = 16; // 128 bits
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 128;



    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private static byte[] decodeSalt(String salt) {
        return Base64.getDecoder().decode(salt);
    }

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

    public static boolean verify(String password, String hashedPassword, String salt) {
        String hashedInput = hash(password, salt);
        return hashedInput.equals(hashedPassword);
    }
}
