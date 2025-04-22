package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UserBookDao {

    private final Connection connection;
    private final DateTimeFormatter formatter;


    public UserBookDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection required");
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    }


    boolean save(UserBook userBook) {

        String SQLQuery = """
                INSERT INTO userbook(isbn,num_user)
                values(?,?)
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setLong(1, userBook.getIsbn());
            pstmt.setInt(2, userBook.getNum_user());
            int rows_inserted = pstmt.executeUpdate();
            return rows_inserted > 0;
        } catch (SQLException e) {
            System.out.println("UserBooKDao : save : " + e.getMessage());
            return false;
        }
    }


    Optional<Book> findByID(long ISBN, String current_user) {
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE u.isbn = ? AND u.num_user = (select num_user from users  where pseudo = ?)
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setLong(1, ISBN);
            pstmt.setString(2, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                if (!result.next()) {
                    return Optional.empty();
                }
                long isbn = result.getLong("isbn");
                String title = result.getString("title");
                String author = result.getString("author");
                String description = result.getString("description");
                int total_pages = result.getInt("total_pages");
                String cover = result.getString("cover_images");
                String publishers = result.getString("publishers");

                String date_published = result.getString("publish_date");
                LocalDate publish_date = LocalDate.parse(date_published, formatter);

                String date_added = result.getString("added_date").substring(0, 10);
                LocalDate added_date = LocalDate.parse(date_added, formatter);

                Book book = new Book(isbn, author, title, description, cover, total_pages,
                        publishers, publish_date, added_date);
                return Optional.of(book);
            }
        } catch (SQLException ex) {
            return Optional.empty();
        }
    }

      /*
    List<Book> findByAuthor(String authorName, int num_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE b.author = ? AND u.num_user = ?
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, authorName);
            pstmt.setInt(2, num_user);
            ResultSet result = pstmt.executeQuery();

            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date");
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, title, author, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }

            }

        } catch (SQLException ex) {
            return null;
        }
        return books;
    }

*/

    List<Book> findAll(String current_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE u.num_user = (select num_user from users  where pseudo = ?)
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date").substring(0, 10);
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, author, title, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return books;
    }

    List<Book> findByTitle(String titleBook, String current_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                JOIN users s ON s.num_user = u.num_user
                WHERE u.num_user = (select num_user from users  where pseudo = ?) AND b.title like ?
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            pstmt.setString(2, "%" + titleBook + "%");
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date");
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, author, title, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return books;
    }

    List<Book> findToReadBooks(String current_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE u.num_user = (select num_user from users  where pseudo = ?) AND u.status_id = 1
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date").substring(0, 10);
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, author, title, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return books;
    }

    List<Book> findFinishedBooks(String current_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE u.num_user = (select num_user from users  where pseudo = ?) AND u.status_id = 3
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date").substring(0, 10);
                    ;
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, author, title, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return books;
    }

    List<Book> findAbandonedBooks(String current_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE u.num_user = (select num_user from users  where pseudo = ?) AND u.status_id = 4
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date").substring(0, 10);
                    ;
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, author, title, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return books;
    }

    List<Book> findInProgressBooks(String current_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE u.num_user = (select num_user from users  where pseudo = ?) AND u.status_id = 2
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date").substring(0, 10);
                    ;
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, author, title, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return books;
    }

    List<Book> findFavoriteBooks(String current_user) {
        List<Book> books = new ArrayList<>();
        String SQLQuery = """
                SELECT b.isbn,b.title,b.author,b.description,b.total_pages,b.cover_images,b.publishers,b.publish_date,b.added_date
                FROM books b
                JOIN userbook u ON b.isbn = u.isbn
                WHERE u.num_user = (select num_user from users  where pseudo = ?) AND u.favorite = 1
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    String title = result.getString("title");
                    String author = result.getString("author");
                    String description = result.getString("description");
                    int total_pages = result.getInt("total_pages");
                    String cover = result.getString("cover_images");
                    String publishers = result.getString("publishers");

                    String date_published = result.getString("publish_date");
                    LocalDate publish_date = LocalDate.parse(date_published, formatter);

                    String date_added = result.getString("added_date").substring(0, 10);
                    ;
                    LocalDate added_date = LocalDate.parse(date_added, formatter);

                    Book book = new Book(isbn, author, title, description, cover, total_pages,
                            publishers, publish_date, added_date);
                    books.add(book);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return books;
    }

    boolean updateCurrentPage(long ISBN, String current_user, int current_page) {
        String SQLQuery = """
                UPDATE userbook
                SET current_page = ?
                WHERE isbn = ? AND num_user = (select num_user from users  where pseudo = ?)
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {

            pstmt.setInt(1, current_page);
            pstmt.setLong(2, ISBN);
            pstmt.setString(3, current_user);

            int rows_updated = pstmt.executeUpdate();
            return rows_updated > 0;
        } catch (SQLException ex) {
            return false;

        }
    }

    boolean updateFavorite(int isFavorite, long ISBN, String current_user) {
        String SQLQuery = """
                UPDATE userbook
                SET favorite = ?
                WHERE isbn = ? AND num_user = (select num_user from users  where pseudo = ?);
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setInt(1, isFavorite);
            pstmt.setLong(2, ISBN);
            pstmt.setString(3, current_user);
            int rows_updated = pstmt.executeUpdate();
            return rows_updated > 0;
        } catch (SQLException ex) {
            return false;
        }

    }

    boolean updateStatus(ReadingStatus readingStatus, long ISBN, String current_user) {


        String SQLQuery = """
                UPDATE userbook
                SET status_id = ?
                WHERE isbn = ? AND num_user = (select num_user from users  where pseudo = ?);
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setInt(1, readingStatus.getId());
            pstmt.setLong(2, ISBN);
            pstmt.setString(3, current_user);
            int rows_updated = pstmt.executeUpdate();
            return rows_updated > 0;
        } catch (SQLException ex) {
            return false;
        }

    }

    boolean updateRating(long ISBN, String current_user, int romance_rating, int fun_rating, int fantasy_rating, int thriller_rating, int educational_rating, int originality_rating) {

        String SQLQuery = """
                UPDATE userbook
                SET romance_rating = ?,
                    fun_rating = ?,
                    fantasy_rating = ?,
                    thriller_rating = ?,
                    educational_rating = ?,
                    originality_rating = ?
                WHERE isbn = ? AND num_user = (select num_user from users  where pseudo = ?);
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setInt(1, romance_rating);
            pstmt.setInt(2, fun_rating);
            pstmt.setInt(3, fantasy_rating);
            pstmt.setInt(4, thriller_rating);
            pstmt.setInt(5, educational_rating);
            pstmt.setInt(6, originality_rating);
            pstmt.setLong(7, ISBN);
            pstmt.setString(8, current_user);
            int rows_updated = pstmt.executeUpdate();
            return rows_updated > 0;
        } catch (SQLException ex) {
            return false;
        }

    }


    boolean update_date_started(long ISBN, String current_user, LocalDate date_started) {

        String SQLQuery = """
                UPDATE userbook
                set date_started = ?
                where isbn = ? and num_user = (select num_user from users  where pseudo = ?)
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            String date = formatter.format(date_started);
            pstmt.setString(1, date);
            pstmt.setLong(2, ISBN);
            pstmt.setString(3, current_user);
            int rows_updated = pstmt.executeUpdate();
            return rows_updated > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    boolean update_date_finished(long ISBN, String current_user, LocalDate date_finished) {

        String SQLQuery = """
                UPDATE userbook
                set date_finished = ?
                where isbn = ? and num_user = (select num_user from users  where pseudo = ?)
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            String date = formatter.format(date_finished);
            pstmt.setString(1, date);
            pstmt.setLong(2, ISBN);
            pstmt.setString(3, current_user);
            int rows_updated = pstmt.executeUpdate();
            return rows_updated > 0;
        } catch (SQLException e) {
            return false;
        }
    }


    ReadingStatus getStatus(long ISBN, String current_user) {

        String SQLQuery = "SELECT status_id  FROM userbook WHERE isbn = ? AND num_user = (select num_user from users  where pseudo = ?)";

        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setLong(1, ISBN);
            pstmt.setString(2, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                int id = result.getInt("status_id");

                try {
                    return ReadingStatus.fromId(id);

                }catch (IllegalArgumentException ex){
                    return null;
                }

            }


        } catch (SQLException ex) {
            return null;
        }
    }

/*
    int get_current_page(long ISBN, int num_user) {
        if (findByID(ISBN, num_user).isEmpty()) {
            return -1;
        }

        String SQLQuery = "SELECT current_page FROM userbook WHERE isbn = ? AND num_user = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setLong(1, ISBN);
            pstmt.setInt(2, num_user);
            ResultSet result = pstmt.executeQuery();
            {
                return result.getInt("current_page");
            }

        } catch (SQLException ex) {
            return -1;

        }
    }




    LocalDate get_date_started(long ISBN, int num_user) {
        if (findByID(ISBN, num_user).isEmpty()) {
            return null;
        }
        String SQLQuery = "SELECT date_started from userbook WHERE isbn = ? AND num_user = ?";

        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setLong(1, ISBN);
            pstmt.setInt(2, num_user);
            ResultSet result = pstmt.executeQuery();
            {
                String date_started = result.getString("date_started");

                return date_started == null ? null : LocalDate.parse(date_started, formatter);
            }
        } catch (SQLException e) {
            return null;
        }

    }

    LocalDate get_date_finished(long ISBN, int num_user) {
        if (findByID(ISBN, num_user).isEmpty()) {
            return null;
        }
        String SQLQuery = "SELECT date_finished from userbook WHERE isbn = ? AND num_user = ?";

        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setLong(1, ISBN);
            pstmt.setInt(2, num_user);
            ResultSet result = pstmt.executeQuery();
            {
                String date_finished = result.getString("date_finished");
                return date_finished == null ? null :  LocalDate.parse(date_finished, formatter);

            }
        } catch (SQLException e) {
            return null;
        }

    }
*/

    boolean delete(long ISBN, String current_user) {


        String SQLQuery = "DELETE FROM userbook WHERE isbn = ? AND num_user = (select num_user from users  where pseudo = ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setLong(1, ISBN);
            pstmt.setString(2, current_user);

            int rows_deleted = pstmt.executeUpdate();
            return rows_deleted > 0;
        } catch (SQLException ex) {
            return false;
        }
    }

    List<UserBook> findAllLibrary(String current_user) {
        List<UserBook> userbooks = new ArrayList<>();
        String SQLQuery = """
                SELECT *
                FROM userbook
                where num_user = (select num_user from users  where pseudo = ?)
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setString(1, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                while (result.next()) {
                    long isbn = result.getLong("isbn");
                    int status_id = result.getInt("status_id");
                    int current_page = result.getInt("current_page");

                    String date_start = result.getString("date_started");
                    LocalDate started_date = date_start == null ? null : LocalDate.parse(date_start, formatter);

                    String date_end = result.getString("date_started");
                    LocalDate finished_date = date_end == null ? null : LocalDate.parse(date_end, formatter);

                    boolean favorite = result.getBoolean("favorite");
                    int romance_rating = result.getInt("romance_rating");
                    int fantasy_rating = result.getInt("fantasy_rating");
                    int thriller_rating = result.getInt("thriller_rating");
                    int fun_rating = result.getInt("fun_rating");
                    int educational_rating = result.getInt("educational_rating");
                    int originality_rating = result.getInt("originality_rating");
                    int num_user = result.getInt("num_user");

                    UserBook userBook = new UserBook(isbn, status_id, current_page, started_date, finished_date
                            , favorite, num_user, romance_rating, fantasy_rating, thriller_rating, fun_rating, educational_rating, originality_rating);

                    userbooks.add(userBook);
                }
            }
        } catch (SQLException E) {
            return null;
        }
        return userbooks;
    }

    Optional<UserBook> findUserBookByID(long ISBN, String current_user) {
        String SQLQuery = """
                SELECT *
                FROM userbook
                WHERE isbn = ? AND num_user = (select num_user from users  where pseudo = ?)
                """;
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setLong(1, ISBN);
            pstmt.setString(2, current_user);
            ResultSet result = pstmt.executeQuery();
            {
                if (!result.next()) {
                    return Optional.empty();
                }
                long isbn = result.getLong("isbn");
                int status_id = result.getInt("status_id");
                int current_page = result.getInt("current_page");
;
                String date_start = result.getString("date_started");
                LocalDate started_date = date_start == null ? null : LocalDate.parse(date_start, formatter);
                String date_end= result.getString("date_started");
                LocalDate finished_date = date_end == null ? null : LocalDate.parse(date_end, formatter);


                boolean favorite = result.getBoolean("favorite");
                int romance_rating = result.getInt("romance_rating");
                int fantasy_rating = result.getInt("fantasy_rating");
                int thriller_rating = result.getInt("thriller_rating");
                int fun_rating = result.getInt("fun_rating");
                int educational_rating = result.getInt("educational_rating");
                int originality_rating = result.getInt("originality_rating");
                int num_user = result.getInt("num_user");

                UserBook userBook = new UserBook(isbn, status_id, current_page, started_date, finished_date
                        , favorite, num_user, romance_rating, fantasy_rating, thriller_rating, fun_rating, educational_rating, originality_rating);

                return Optional.of(userBook);
            }
        } catch (SQLException ex) {
            return Optional.empty();
        }
    }

}
