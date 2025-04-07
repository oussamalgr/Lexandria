package be.esi.lexandria.model.repository;


import be.esi.lexandria.model.dto.User;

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

    Optional<User> findByID(int id_user) {
        String SQLQuery = "SELECT * FROM users WHERE num_user = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setInt(1, id_user);
            ResultSet result = pstmt.executeQuery();
            {
                if (!result.next()) {
                    return Optional.empty();
                }
                int num_user = result.getInt("num_user");
                String pseudo = result.getString("pseudo");
                String profilePicture = result.getString("profile_picture");
                User user = new User(num_user, pseudo, profilePicture);
                return Optional.empty();
            }

        } catch (SQLException e) {
            return Optional.empty();
        }


    }


    boolean save(User user) {
        if (findByPseudo(user.getPseudo())) {
            return false;
        }
        String SQLQuery = """
                INSERT INTO users(num_user,pseudo,profile_picture)
                values(?,?,?)
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setInt(1, user.getNumber());
            pstmt.setString(2, user.getPseudo());

            if (user.getProfile_picture().isEmpty()) {
                pstmt.setString(3, "avatar.png");
            } else {
                pstmt.setString(3, user.getProfile_picture());
            }

            int row_saved = pstmt.executeUpdate();
            return row_saved > 0;
        } catch (SQLException ex) {
            System.out.println(ex);
            return false;
        }
    }

    List<User> findAll() {
        List<User> users = new ArrayList<>();
        String SQLQuery = "select * from users";
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
             ResultSet result = pstmt.executeQuery()) {
            while (result.next()) {
                int id_user = result.getInt("num_user");
                String pseudo = result.getString("pseudo");
                String profilePicture = result.getString("profile_picture");
                User user = new User(id_user, pseudo, profilePicture);
                users.add(user);
            }

        } catch (SQLException ex) {
            return null;
        }
        return users;
    }

    boolean delete(int id_user) {
        String SQLQuery = """
                DELETE FROM users
                WHERE num_user = ?
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setInt(1, id_user);
            int row_deleted = pstmt.executeUpdate();
            return row_deleted > 0;
        } catch (SQLException e) {
            return false;
        }
    }


    private boolean findByPseudo(String pseudo) {
        String SQLQuery = "select * from users where lower(pseudo) = lower(?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, pseudo);
            ResultSet result = pstmt.executeQuery();
            {
                if (result.next()) {
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            return false;
        }
    }
}
