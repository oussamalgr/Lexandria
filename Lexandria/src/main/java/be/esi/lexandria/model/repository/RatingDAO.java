package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Rating;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RatingDAO {
    private Connection connection;

    public RatingDAO(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connexion requise");
    }

    public boolean save(Rating rating) {
        return insert(rating);
    }

    private boolean insert(Rating rating) {
        String sql = """
                INSERT INTO\s
                    ratings (book_isbn, romance_rating, thriller_rating, fantasy_rating, fun_rating,
                    educational_rating, originality_rating)\s
                VALUES\s
                    (?, ?, ?, ?, ?, ?, ?)
                """;
        boolean inserted = false;
        try (PreparedStatement stmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, rating.getBook_isbn());
            stmt.setInt(2, rating.getRomance_rating());
            stmt.setInt(3, rating.getThriller_rating());
            stmt.setInt(4, rating.getFantasy_rating());
            stmt.setInt(5, rating.getFun_rating());
            stmt.setInt(6, rating.getEducational_rating());
            stmt.setInt(7, rating.getOriginal_rating());
            stmt.executeUpdate();
            inserted = true;
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("Insert RatingDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return inserted;
    }



    public List<Rating> findAll() {
        List<Rating> users = new ArrayList<>();
        String sql = "SELECT * FROM ratings";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                long isbn = rs.getInt("book_isbn");
                int romance = rs.getInt("romance_rating");
                int thriller = rs.getInt("thriller_rating");
                int fantasy = rs.getInt("fantasy_rating");
                int fun = rs.getInt("fun_rating");
                int educational = rs.getInt("educational_rating");
                int originality = rs.getInt("originality_rating");

                Rating rating = new Rating(isbn, romance, thriller, fantasy, fun, educational, originality);
                users.add(rating);
            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("FindAll RatingDao : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return users;
    }


    /*
    default findById(long id) : Rating
    default delete(long id) : boolean
    default ratingRecommandations : List<Book>
    */
}
