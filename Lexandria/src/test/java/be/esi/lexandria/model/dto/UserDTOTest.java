package be.esi.lexandria.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserDTOTest {

    @Test
    @DisplayName("UserDTO constructor with credentials and getters should work correctly")
    void testUserDTOConstructionWithCredentials() {
        // Arrange
        String pseudo = "testUser";
        String hashedPassword = "hashedPassword123";
        String salt = "randomSalt456";

        // Act
        UserDTO userDTO = new UserDTO(pseudo, hashedPassword, salt);

        // Assert
        assertEquals(pseudo, userDTO.getPseudo());
        assertEquals(hashedPassword, userDTO.getHashedPassword());
        assertEquals(salt, userDTO.getSalt());
    }

    @Test
    @DisplayName("UserDTO toString should include user information")
    void testUserDTOToString() {
        // Arrange
        UserDTO user = new UserDTO("testUser", "hashedPassword", "salt123");

        // Act
        String userString = user.toString();

        // Assert
        assertTrue(userString.contains("testUser"), "toString should contain pseudo");
    }

    @Test
    @DisplayName("UserDTO should handle null values properly")
    void testUserDTOWithNullValues() {
        // Arrange & Act
        UserDTO userDTONullCredentials = new UserDTO(null, null, null);

        // Assert
        assertNull(userDTONullCredentials.getPseudo());
        assertNull(userDTONullCredentials.getHashedPassword());
        assertNull(userDTONullCredentials.getSalt());
    }

    @Test
    @DisplayName("UserDTO with same values should be equal")
    void testUserDTOEquality() {
        // Arrange
        UserDTO userDTO1 = new UserDTO("testUser", "hashedPassword", "salt123");
        UserDTO userDTO2 = new UserDTO("testUser", "hashedPassword", "salt123");
        UserDTO userDTO3 = new UserDTO("differentUser", "hashedPassword", "salt123");

        // Assert - UserDTO overrides equals
        assertEquals(userDTO1, userDTO2, "UserDTOs with same values should be equal");
        assertNotEquals(userDTO1, userDTO3, "UserDTOs with different values should not be equal");

        // Test reference equality
        UserDTO sameReference = userDTO1;
        assertEquals(userDTO1, sameReference, "Same reference should be equal");
    }
}