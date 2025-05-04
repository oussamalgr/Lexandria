package be.esi.lexandria.model.repository;


import be.esi.lexandria.model.dto.UserDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Data Access Object (DAO) class for interacting with the "users" table in the database.
 * This class provides methods for saving, retrieving, and deleting user data.
 *
 */
public class UserDao {
    private Connection connection;


    /**
     * Constructor that initializes the connection to the database.
     *
     * @param connection the database connection
     */
    public UserDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection required");
    }

    private boolean findUser(String username) {
        String SQLQuery = "SELECT * FROM users WHERE LOWER(pseudo) = LOWER(?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, username);
            ResultSet result = pstmt.executeQuery();
            {

                return result.next();
            }

        } catch (SQLException e) {
            return false;
        }


    }

    /**
     * Saves a new user to the database.
     *
     * <p>If the user already exists (checked by their username), the save operation will not be executed.</p>
     *
     * @param user the user to save
     * @return true if the user was successfully saved, false if the user already exists or there was an error
     */
    boolean save(UserDTO user) {
        if (findUser(user.getPseudo())) {
            return false;
        }
        String SQLQuery = """
                INSERT INTO users(pseudo,hashed_password,salt)
                values(?,?,?)
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setString(1, user.getPseudo());
            pstmt.setString(2,user.getHashedPassword());
            pstmt.setString(3,user.getSalt());
            int row_saved = pstmt.executeUpdate();
            return row_saved > 0;
        } catch (SQLException ex) {
            System.out.println(ex);
            return false;
        }
    }

    /**
     * Retrieves all users from the "users" table.
     *
     * @return a list of all users, or empty List
     */
    List<UserDTO> findAll() {
        List<UserDTO> users = new ArrayList<>();
        String SQLQuery = "select * from users";
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
             ResultSet result = pstmt.executeQuery()) {
            while (result.next()) {
                String pseudo = result.getString("pseudo");
                String hashed_password = result.getString("hashed_password");
                String salt = result.getString("salt");
                UserDTO user = new UserDTO(pseudo, hashed_password,salt);
                users.add(user);
            }

        } catch (SQLException ex) {
            System.err.println("Error : " + ex);
        }
        return users;
    }

    /**
     * Deletes a user from the database by their username.
     *
     * @param username the username of the user to delete
     * @return true if the user was successfully deleted, false otherwise
     */
    boolean delete(String username) {
        String SQLQuery = """
                DELETE FROM users
                WHERE lower(pseudo) like lower(?)
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setString(1, username);
            int row_deleted = pstmt.executeUpdate();
            return row_deleted > 0;
        } catch (SQLException e) {
            return false;
        }
    }


    /**
     * Retrieves the credentials (username, hashed password, and salt) of a user by their pseudo (username).
     *
     * @param pseudo the pseudo (username) of the user
     * @return an Optional containing the user if found, or an empty Optional if not
     */
     Optional<UserDTO> findCredentialsByPseudo(String pseudo) {
        String SQLQuery = "select * from users where lower(pseudo) = lower(?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, pseudo);
            ResultSet result = pstmt.executeQuery();
            {
                if (!result.next()) {
                    return Optional.empty();
                }
                String username = result.getString("pseudo");
                String hashed_password = result.getString("hashed_password");
                String salt = result.getString("salt");
                UserDTO user = new UserDTO(username,hashed_password,salt);
                return Optional.of(user);
            }
        } catch (SQLException e) {
            return Optional.empty();
        }
    }

    /**
     * Retrieves the user ID for a given username.
     *
     * @param username the username to find the ID for
     * @return the user ID if found, or 0 if an error occurs or the user does not exist
     */
    int findIDByPseudo(String username){
        String SQLQuery = "select num_user from users where lower(pseudo) like lower(?)";
        try{
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1,username);
            ResultSet result = pstmt.executeQuery();
            return result.getInt("num_user");
        }catch (SQLException e){
            return 0;
        }
    }
}
