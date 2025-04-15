package be.esi.lexandria.model.repository;


import be.esi.lexandria.model.dto.UserDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UserDao {
    private Connection connection;


    public UserDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection required");
    }

    Optional<UserDTO> findUser(String username) {
        String SQLQuery = "SELECT * FROM users WHERE LOWER(pseudo) = LOWER(?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, username);
            ResultSet result = pstmt.executeQuery();
            {
                if (!result.next()) {
                    return Optional.empty();
                }
                String pseudo = result.getString("pseudo");
                String profilePicture = result.getString("profile_picture");
                UserDTO user = new UserDTO( pseudo, profilePicture);
                return Optional.of(user);
            }

        } catch (SQLException e) {
            return Optional.empty();
        }


    }


    boolean save(UserDTO user) {
        if (findUser(user.getPseudo()).isPresent()) {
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
            return null;
        }
        return users;
    }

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


    int findIDByPseudo(String username){
        String SQLQuery = "select num_user from users where lower(pseudo) like lower(?)";
        try{
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1,username);
            ResultSet result = pstmt.executeQuery();
            int num_user = result.getInt("num_user");
            return num_user;
        }catch (SQLException e){
            return 0;
        }
    }
}
