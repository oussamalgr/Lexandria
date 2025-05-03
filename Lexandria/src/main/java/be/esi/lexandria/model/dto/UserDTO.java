package be.esi.lexandria.model.dto;

import java.util.Objects;

public class UserDTO {

    private String pseudo;
    private String hashedPassword;
    private String salt;


    public UserDTO(String pseudo, String hashedPassword, String salt){
        this.pseudo = pseudo;
        this.hashedPassword = hashedPassword;
        this.salt = salt;
    }



    public String getHashedPassword() {
        return hashedPassword;
    }

    public String getSalt() {
        return salt;
    }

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
