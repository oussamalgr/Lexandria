package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class RatingDAO {
    private final Connection connection;

    public RatingDAO(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connexion requise");
    }

    long save(Rating rating) {
        long result = 0;
        String sql = "SELECT COUNT(*) FROM rating WHERE book_isbn = ? and num_user = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, rating.getBook_isbn());
            stmt.setInt(2,rating.getIdUser());
            ResultSet rs = stmt.executeQuery();
            boolean found = rs.next() && rs.getInt(1)>0;
            if (found) {
                if (this.update(rating)>0) {
                    result = rating.getBook_isbn();
                }
            } else {
                if (this.insert(rating)) {
                    result = rating.getBook_isbn();
                }
            }
        }
        catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("Save RatingDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return result;
    }

    private boolean insert(Rating rating) {
        String sql = """
                INSERT INTO\s
                    rating (book_isbn, romance_rating, thriller_rating, fantasy_rating, fun_rating,
                    educational_rating, originality_rating,num_user)\s
                VALUES\s
                    (?, ?, ?, ?, ?, ?, ?,?)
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
            stmt.setInt(8,rating.getIdUser());
            stmt.executeUpdate();
            inserted = true;
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("Insert RatingDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return inserted;
    }

    private int update(Rating rating) {
        String sql = """
                UPDATE rating
                SET
                    romance_rating = ?, thriller_rating = ?, fantasy_rating = ?, fun_rating = ?,
                    educational_rating = ?, originality_rating = ?
                WHERE book_isbn = ? and num_user = ?
            
                """;
        int updatedRows = 0;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, rating.getRomance_rating());
            stmt.setInt(2, rating.getThriller_rating());
            stmt.setInt(3, rating.getFantasy_rating());
            stmt.setInt(4, rating.getFun_rating());
            stmt.setInt(5, rating.getEducational_rating());
            stmt.setInt(6, rating.getOriginal_rating());
            stmt.setLong(7,rating.getBook_isbn());
            stmt.setInt(8,rating.getIdUser());
            updatedRows = stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("Update RatingDao : " + e.getMessage());
            System.out.println("=".repeat(100));        }
        return updatedRows; // Retourne le nombre de lignes affectées
    }

    Optional<Rating> findById(long paramIsbn) {
        String sql = """
                SELECT\s
                    *\s
                FROM\s
                    rating
                WHERE\s
                    book_isbn = ?
                """;
        Rating rating = null;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, paramIsbn);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long isbn = rs.getInt("book_isbn");
                    int romance = rs.getInt("romance_rating");
                    int thriller = rs.getInt("thriller_rating");
                    int fantasy = rs.getInt("fantasy_rating");
                    int fun = rs.getInt("fun_rating");
                    int educational = rs.getInt("educational_rating");
                    int originality = rs.getInt("originality_rating");
                    int id_user = rs.getInt("num_user");
                    rating = new Rating(isbn, romance, thriller, fantasy, fun, educational, originality,id_user);
                    return Optional.of(rating);
                }
            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("FindId RatingDao : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return Optional.empty();
    }

    List<Rating> findAll() {
        List<Rating> ratings = new ArrayList<>();
        String sql = "SELECT * FROM rating";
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
                int id_user = rs.getInt("num_user");
                Rating rating = new Rating(isbn, romance, thriller, fantasy, fun, educational, originality,id_user);
                ratings.add(rating);
            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("FindAll RatingDao : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return ratings;
    }

    boolean delete(long isbn) {
        String sql = "DELETE FROM rating WHERE book_isbn = ?";
        boolean result = false;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, isbn);
            stmt.executeUpdate();
            result = true;
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("delete RatingDao : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return result;
    }

    boolean findByISBNandID(long isbn,int id_user){
        String SQLQuery = "SELECT * FROM rating WHERE isbn = ? and num_user= ?";
        try(PreparedStatement stmt = connection.prepareStatement(SQLQuery)){
            stmt.setLong(1,isbn);
            stmt.setInt(2,id_user);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }catch (SQLException e){
            return false;
        }


    }



    List<Book> ratingRecommandations() {
        return new ArrayList<>();
    }
}
