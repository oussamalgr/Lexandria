package be.esi.lexandria.model.dto;

public class UserDTO {

    private int number;
    private String pseudo;
    private String profile_picture;
    private String hashedPassword;
    private String salt;

    public UserDTO(String pseudo, String profile_picture) {
        this.pseudo = pseudo;
        this.profile_picture = profile_picture;
    }

    public UserDTO(String pseudo, String hashedPassword, String salt){
        this.pseudo = pseudo;
        this.hashedPassword = hashedPassword;
        this.salt = salt;
    }

    public int getNumber() {
        return number;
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

    public String getProfile_picture() {
        return profile_picture;
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                "number=" + number +
                ", pseudo='" + pseudo + '\'' +
                ", profile_picture='" + profile_picture + '\'' +
                '}';
    }
}
