package be.esi.lexandria.model.dto;

import java.util.Objects;

/**
 * Data Transfer Object representing a user in the Lexandria system.
 * <p>
 * This class contains user information like username (pseudo),
 * and authentication details (hashed password and salt). It's used to transfer user
 * data between different parts of the application without exposing implementation details.
 */
public class UserDTO {

    private String pseudo;
    private String hashedPassword;
    private String salt;


    /**
     * Creates a new UserDTO with authentication information.
     *
     * @param pseudo         The user's username/pseudonym
     * @param hashedPassword The user's hashed password
     * @param salt           The salt used for password hashing
     */
    public UserDTO(String pseudo, String hashedPassword, String salt) {
        this.pseudo = pseudo;
        this.hashedPassword = hashedPassword;
        this.salt = salt;
    }


    /**
     * Gets the user's hashed password.
     *
     * @return The hashed password
     */
    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * Gets the salt used for password hashing.
     *
     * @return The password salt
     */
    public String getSalt() {
        return salt;
    }

    /**
     * Gets the user's username/pseudonym.
     *
     * @return The username
     */
    public String getPseudo() {
        return pseudo;
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                ", pseudo='" + pseudo + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDTO userDTO = (UserDTO) o;
        return Objects.equals(pseudo, userDTO.pseudo) && Objects.equals(hashedPassword, userDTO.hashedPassword) && Objects.equals(salt, userDTO.salt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pseudo, hashedPassword, salt);
    }
}
