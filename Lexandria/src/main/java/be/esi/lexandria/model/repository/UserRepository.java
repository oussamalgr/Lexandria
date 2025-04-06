package be.esi.lexandria.model.repository;


import be.esi.lexandria.model.dto.User;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {


    private final UserDao userDao;
    private final Map<Integer, User> userCache;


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
        userDao.findAll().forEach(user -> userCache.put(user.getNumber(),user));
    }

    public Optional<User> findByID(int id_user){
        return Optional.ofNullable(userCache.get(id_user)).or(() -> userDao.findByID(id_user));
    }

    public List<User> findAll(){
        return new ArrayList<>(userCache.values());
    }
    public boolean save(User user){
        if(userDao.save(user)){
            userCache.put(user.getNumber(),user);
            return true;
        };
        return false;
    }

    public boolean delete(int id_user){
        if(userDao.delete(id_user)){
            userCache.remove(id_user);
            return  true;
        }
        return false;

    }

    public void close(){
        ConnectionManager.close();
    }

}
