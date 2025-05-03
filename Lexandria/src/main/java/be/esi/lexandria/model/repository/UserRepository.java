package be.esi.lexandria.model.repository;


import be.esi.lexandria.model.dto.UserDTO;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {


    private final UserDao userDao;
    private final Map<String, UserDTO> userCache;


    public UserRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.userDao = new UserDao(connection);
        this.userCache = new ConcurrentHashMap<>();
        loadCache();
    }

    UserRepository(UserDao UserDao) {
        this.userDao = Objects.requireNonNull(UserDao, "bookDao is required");
        this.userCache = new ConcurrentHashMap<>();
        loadCache();
    }

    private void loadCache() {
        userDao.findAll().forEach(user -> userCache.put(user.getPseudo(),user));
    }

    /*



    public Optional<UserDTO> findByPseudo(String pseudo){
        return Optional.ofNullable(userCache.get(pseudo)).or(() -> userDao.findCredentialsByPseudo(pseudo));
    }
 */
    public List<UserDTO> findAll(){
        return new ArrayList<>(userCache.values());
    }
    public boolean save(UserDTO user){
        if(userDao.save(user)){
            userCache.put(user.getPseudo(),user);
            return true;
        };
        return false;
    }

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


    public int findIDByPseudo(String username){
        return userDao.findIDByPseudo(username);
    }

}
