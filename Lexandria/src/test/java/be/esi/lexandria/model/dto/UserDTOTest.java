package be.esi.lexandria.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserDTOTest {

    @Test
    @DisplayName("UserDTO constructor with profile picture and getters should work correctly")
    void testUserDTOConstructionWithProfilePicture() {
        // Arrange
        String pseudo = "testUser";
        String profilePicture = "profile.jpg";

        // Act
        UserDTO userDTO = new UserDTO(pseudo, profilePicture);

        // Assert
        assertEquals(pseudo, userDTO.getPseudo());
        assertNull(userDTO.getHashedPassword());
        assertNull(userDTO.getSalt());
    }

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
        UserDTO userWithPicture = new UserDTO("testUser", "profile.jpg");

        // Act
        String userString = userWithPicture.toString();

        // Assert
        assertTrue(userString.contains("testUser"), "toString should contain pseudo");
        assertTrue(userString.contains("profile.jpg"), "toString should contain profile_picture");
        assertTrue(userString.contains("number=0"), "toString should contain number");
    }

    @Test
    @DisplayName("UserDTO should handle null values properly")
    void testUserDTOWithNullValues() {
        // Arrange & Act
        UserDTO userDTONullPicture = new UserDTO("testUser", null);
        UserDTO userDTONullCredentials = new UserDTO(null, null, null);

        // Assert
        assertEquals("testUser", userDTONullPicture.getPseudo());

        assertNull(userDTONullCredentials.getPseudo());
        assertNull(userDTONullCredentials.getHashedPassword());
        assertNull(userDTONullCredentials.getSalt());
    }

    @Test
    @DisplayName("UserDTO with same values should be considered different objects")
    void testUserDTOEquality() {
        // Arrange
        UserDTO userDTO1 = new UserDTO("testUser", "profile.jpg");
        UserDTO userDTO2 = new UserDTO("testUser", "profile.jpg");

        // Assert - UserDTO doesn't override equals, so reference equality is used
        assertNotEquals(userDTO1, userDTO2, "Different UserDTO instances should not be equal");

        // Test reference equality
        UserDTO sameReference = userDTO1;
        assertEquals(userDTO1, sameReference, "Same reference should be equal");
    }
}