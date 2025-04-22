package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Comment;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CommentDAO {
    private final Connection connection;
    private final DateTimeFormatter formatter;

    public CommentDAO(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connection is required");
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    }

    int save(Comment comment) {
        String sql = "SELECT COUNT(*) FROM Comments WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, comment.getId());
            ResultSet rs = stmt.executeQuery();
            boolean exists = rs.next() && rs.getInt(1) > 0;
            if (exists) {
                int updated = update(comment);
                return updated > 0 ? comment.getId() : -1;
            } else {
                return insert(comment);
            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("save CommentDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
            return -1;
        }
    }

    private int insert(Comment comment) {
        String sql = """
                INSERT INTO Comments (comment_text, comment_date, book_isbn, NumUser)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, comment.getComment_text());
            stmt.setString(2, formatter.format(comment.getComment_date()));
            stmt.setLong(3, comment.getBook_isbn());
            stmt.setInt(4, comment.getNum_user());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1); // ID généré
                }
            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("insert CommentDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return -1;
    }

    int update(Comment comment) {
        String sql = """
                UPDATE Comments
                SET comment_text = ?, comment_date = ?, book_isbn = ?, NumUser = ?
                WHERE id = ?
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, comment.getComment_text());
            stmt.setString(2, formatter.format(comment.getComment_date()));
            stmt.setLong(3, comment.getBook_isbn());
            stmt.setInt(4, comment.getNum_user());
            stmt.setInt(5, comment.getId());

            return stmt.executeUpdate(); // nombre de lignes modifiées
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("update CommentDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
            return 0;
        }
    }

    List<Comment> findAll() {
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT * FROM Comments";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                comments.add(extractCommentFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("FindAll CommentDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return comments;
    }

    Optional<Comment> findById(int id) {
        String sql = "SELECT * FROM Comments WHERE id = ?";
        Comment comment = null;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                comment = extractCommentFromResultSet(rs);
                return Optional.of(comment);
            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("FindById CommentDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return Optional.empty();
    }


    boolean delete(int id) {
        String sql = "DELETE FROM Comments WHERE id = ?";
        boolean deleted = false;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            deleted = stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("Delete CommentDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return deleted;
    }

    private Comment extractCommentFromResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String text = rs.getString("comment_text");
        String date_comment = rs.getString("comment_date");
        LocalDate date = LocalDate.parse(date_comment, formatter);
        long isbn = rs.getLong("book_isbn");
        int user = rs.getInt("NumUser");

        return  new Comment(id, text, date, isbn, user);
    }


    List<Comment> findAllCommentOfISBN(long isbn) {
        List<Comment> comments = new ArrayList<>();
        String sql = """
                SELECT id,comment_text,comment_date,pseudo,book_isbn,NumUser
                FROM Comments c
                join users u on c.numuser = u.num_user
                where c.book_isbn = ?
                """;
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setLong(1, isbn);
            ResultSet rs = stmt.executeQuery();
            {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String text = rs.getString("comment_text");
                    String date_comment = rs.getString("comment_date");
                    LocalDate date = LocalDate.parse(date_comment, formatter);
                    String pseudo = rs.getString("pseudo");
                    long bookIsbn = rs.getLong("book_isbn");
                    int user = rs.getInt("NumUser");

                    Comment comment =  new Comment(id,text,date,bookIsbn,user,pseudo);
                    comments.add(comment);
                }

            }
        } catch (SQLException e) {
            System.out.println("=".repeat(100));
            System.out.println("FindAllCommentByISBN CommentDAO : " + e.getMessage());
            System.out.println("=".repeat(100));
        }
        return comments;
    }


}
