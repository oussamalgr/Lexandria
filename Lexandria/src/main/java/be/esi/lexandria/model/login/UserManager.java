package be.esi.lexandria.model.login;

import be.esi.lexandria.model.dto.UserDTO;
import be.esi.lexandria.model.repository.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.Objects;
/**
 * Handles user authentication, registration, and session state.
 * Acts as a service layer between the application and the user repository.
 */
public class UserManager {

    private UserRepository userRepository;
    private static boolean Authenticated = false;
    private static String USERNAME = null;
    private static int ID = -1;

    /**
     * Default constructor initializing the user repository.
     */
    public UserManager() {
        this.userRepository = new UserRepository();
    }

    /**
     * Constructor used for testing purposes, allowing injection of a mock repository.
     *
     * @param userRepository The user repository to be used.
     */
    UserManager(UserRepository userRepository){
        this.userRepository = userRepository;
    }


    /**
     * Authenticates a user with the given username and password.
     * Fails if a user is already authenticated.
     *
     * @param username The username to authenticate.
     * @param password The password to verify.
     * @return true if authentication is successful; false otherwise.
     */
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
    /**
     * Returns the username of the currently authenticated user.
     *
     * @return The authenticated username, or null if no user is authenticated.
     */
    public static String getUsername(){
        return USERNAME;
    }

    /**
     * Registers a new user with the given username and password.
     * The password is hashed and salted before storage.
     *
     * @param username The username for the new user.
     * @param password The password to hash and store.
     * @return true if registration was successful; false otherwise.
     */
    public boolean register(String username, String password) {
        String generated_salt = PasswordUtils.generateSalt();
        String hashed_password = PasswordUtils.hash(password, generated_salt);
        return userRepository.save(new UserDTO(username, hashed_password, generated_salt));

    }
    /**
     * Logs out the currently authenticated user and resets session-related fields.
     */
    public void logout(){
        Authenticated = false;
        USERNAME  = null;
        ID = -1;
    }

    /**
     * Returns the ID of the currently authenticated user.
     *
     * @return The user ID, or -1 if no user is authenticated.
     */
    public static int getUserId() {
        return ID;
    }

    /**
     * Indicates whether a user is currently authenticated.
     *
     * @return true if a user is authenticated; false otherwise.
     */
    public static boolean isAuthenticated() {
        return Authenticated;
    }
}
