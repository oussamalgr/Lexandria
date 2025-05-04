package be.esi.lexandria.model.login;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {

    @Test
    void testGeneratedSalt(){
        System.out.println("testGeneratedSalt");
        String salt1 = PasswordUtils.generateSalt();
        assertNotNull(salt1);

    }

    @Test
    void testGenerateSaltShouldBeRandom(){
        System.out.println("testGenerateSaltShouldBeRandom");
        String salt1 = PasswordUtils.generateSalt();
        String salt2 = PasswordUtils.generateSalt();
        // generate salt should be random
        assertNotEquals(salt1, salt2);

    }

    @Test
    void testHashConsistency(){
        System.out.println("testHashConsistency");
        String password = "myPassword";
        String salt = PasswordUtils.generateSalt();
        String hashedPassWordOne = PasswordUtils.hash(password,salt);
        String hashedPassWordTwo = PasswordUtils.hash(password,salt);
        assertNotNull(hashedPassWordOne);
        // with the same password and salt the hashed output should be the same
        assertEquals(hashedPassWordOne,hashedPassWordTwo);
    }
    @Test
    public void testHashDifferenceWithDifferentSalt() {
        System.out.println("testHashDifferenceWithDifferentSalt");
        String password = "mySecretPassword";
        String salt1 = PasswordUtils.generateSalt();
        String salt2 = PasswordUtils.generateSalt();

        String hash1 = PasswordUtils.hash(password, salt1);
        String hash2 = PasswordUtils.hash(password, salt2);
        // same password but different salt should not be equals
        assertNotEquals(hash1, hash2);
    }

    @Test
    void testVerifyCorrect(){
        System.out.println("testVerifyCorrect");
        String password = "myPassword";
        String salt = PasswordUtils.generateSalt();
        String hashedPassword = PasswordUtils.hash(password,salt);
        // Verifies whether the provided password matches the hashed password using the same salt
        boolean result = PasswordUtils.verify(password,hashedPassword,salt);
        assertTrue(result);
    }

    @Test
    void testVerifyWrong(){
        System.out.println("testVerifyWrong");
        String password = "myPassword";
        String salt = PasswordUtils.generateSalt();
        String hashedPassword = PasswordUtils.hash(password,salt);
        // Verifies whether the provided password matches the hashed password using the same salt
        boolean result = PasswordUtils.verify("otherPassword",hashedPassword,salt);
        assertFalse(result);
    }

}