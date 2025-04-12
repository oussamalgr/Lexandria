package be.esi.lexandria.model.dto;

public class User {

    private int number;
    private String pseudo;
    private String profile_picture;
    private String hashedPassword;
    private String salt;

    public User(int number, String pseudo, String profile_picture) {
        this.number = number;
        this.pseudo = pseudo;
        this.profile_picture = profile_picture;
    }

    public User(String pseudo,String hashedPassword,String salt){
        this.pseudo = pseudo;
        this.hashedPassword = hashedPassword;
        this.salt = salt;
    }

    public int getNumber() {
        return number;
    }



    public String getPseudo() {
        return pseudo;
    }

    public String getProfile_picture() {
        return profile_picture;
    }

    @Override
    public String toString() {
        return "User{" +
                "number=" + number +
                ", pseudo='" + pseudo + '\'' +
                ", profile_picture='" + profile_picture + '\'' +
                '}';
    }
}
