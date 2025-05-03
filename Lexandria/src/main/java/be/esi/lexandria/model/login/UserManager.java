package be.esi.lexandria.model.login;

import be.esi.lexandria.model.dto.UserDTO;
import be.esi.lexandria.model.repository.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class UserManager {

    private UserRepository userRepository;
    private static boolean Authenticated = false;
    private static String USERNAME = null;
    private static int ID = -1;
    public UserManager() {
        this.userRepository = new UserRepository();
    }

    /**
     * Used for the test
     * @param userRepository
     */
    UserManager(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public boolean authenticate(String username, String password) {
        if(Authenticated && USERNAME != null){
            return false;
        }
        List<UserDTO> users = userRepository.findAll();
        for (UserDTO user : users) {
            if (username.equalsIgnoreCase(user.getPseudo())) {
                USERNAME = username;
                Authenticated = PasswordUtils.verify(password, user.getHashedPassword(), user.getSalt());
                ID = userRepository.findIDByPseudo(USERNAME);
                break;
            }
        }
        return Authenticated;

    }

    public static String getUsername(){
        return USERNAME;
    }

    public boolean register(String username, String password) {
        String generated_salt = PasswordUtils.generateSalt();
        String hashed_password = PasswordUtils.hash(password, generated_salt);
        return userRepository.save(new UserDTO(username, hashed_password, generated_salt));

    }
    public void logout(){
        Authenticated = false;
        USERNAME  = null;
        ID = -1;
    }


    public static int getUserId() {
        return ID;
    }

    public static boolean isAuthenticated() {
        return Authenticated;
    }
}
