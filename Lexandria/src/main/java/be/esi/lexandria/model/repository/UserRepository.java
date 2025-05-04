package be.esi.lexandria.model.repository;


import be.esi.lexandria.model.dto.UserDTO;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
/**
 * The {@code UserRepository} class manages user-related operations by interacting with the database
 * through {@link UserDao}. It handles user data retrieval, saving, and deletion, and uses a cache
 * to reduce database access and improve performance.
 */
public class UserRepository {


    private final UserDao userDao;
    private final Map<String, UserDTO> userCache;

    /**
     * Creates a {@code UserRepository}, initializes the DAO, and loads all users into a cache.
     */
    public UserRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.userDao = new UserDao(connection);
        this.userCache = new ConcurrentHashMap<>();
        loadCache();
    }

    /**
     * Creates a {@code UserRepository} with a custom {@link UserDao} instance.
     * Intended for testing or dependency injection.
     *
     * @param userDao the DAO to use for user data operations
     */
    UserRepository(UserDao UserDao) {
        this.userDao = Objects.requireNonNull(UserDao, "userDao is required");
        this.userCache = new ConcurrentHashMap<>();
        loadCache();
    }

    private void loadCache() {
        userDao.findAll().forEach(user -> userCache.put(user.getPseudo(),user));
    }

    /**
     * Retrieves all users from the cache.
     *
     * @return a list of all users
     * @see UserDao#findAll()
     */
    public List<UserDTO> findAll(){
        return new ArrayList<>(userCache.values());
    }
    /**
     * Saves a user to the database and updates the cache.
     *
     * @param user the user to save
     * @return true if the save was successful, false otherwise
     * @see UserDao#save(UserDTO) 
     */
    public boolean save(UserDTO user){
        if(userDao.save(user)){
            userCache.put(user.getPseudo(),user);
            return true;
        }
        return false;
    }


    /**
     * Deletes a user by pseudo from the database and removes them from the cache.
     *
     * @param pseudo the user's pseudo
     * @return true if 'the delete' was successful, false otherwise
     * @see UserDao#delete(String) 
     */
    public boolean delete(String pseudo){
        if(userDao.delete(pseudo)){
            userCache.remove(pseudo);
            return  true;
        }
        return false;

    }

    private void close(){
        ConnectionManager.close();
    }

    /**
     * Finds the user ID associated with a given username.
     *
     * @param username the user's pseudo
     * @return the user's ID
     * @see UserDao#findIDByPseudo(String) 
     */
    public int findIDByPseudo(String username){
        return userDao.findIDByPseudo(username);
    }

}
