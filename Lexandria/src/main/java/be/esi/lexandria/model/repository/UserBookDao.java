package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;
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
/**
 * Data Access Object (DAO) class responsible for interacting with the `userbook` table in the database.
 * Provides CRUD operations for managing the relationship between users and their books,
 * including saving, retrieving, and updating user-specific book information, such as reading status, ratings,
 * current page, and more.
 */
public class UserBookDao {

    private final Connection connection;
    private final DateTimeFormatter formatter;

    /**
     * Constructor that initializes the `UserBookDao` with the database connection.
     *
     * @param connection The connection to the database.
     * @throws NullPointerException If the connection is null.
     */
    public UserBookDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection required");
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    }
    /**
     * Saves an userbook to the database
     * @param userBook userbook to be saved
     * @return true if successfully saved, false otherwise
     */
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

    /**
     * Retrieves a book belonging to the current user by its ID (ISBN)
     * @param ISBN - ID of the book
     * @param current_user - Username of the logged-in user
     * @return a book if found, Optional.empty() if not
     */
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


    /**
     * Retrieves all books belonging to the current_user
     * @param current_user - Username of the logged-in user
     * @return a list of books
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

    /**
     * Retrieves all 'TO_READ' books from the current user's library
     * @param current_user - Username of the logged-in user
     * @return a list of books
     */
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
    /**
     * Retrieves all 'FINISHED' books from the current user's library
     * @param current_user - Username of the logged-in user
     * @return a list of books
     */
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

    /**
     * Retrieves all 'ABANDONED' books from the current user's library
     * @param current_user - Username of the logged-in user
     * @return a list of books
     */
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
    /**
     * Retrieves all 'IN-PROGRESS' books from the current user's library
     * @param current_user - Username of the logged-in user
     * @return a list of books
     */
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

    /**
     * Retrieves all 'favorite' books from the current user's library
     * @param current_user - Username of the logged-in user
     * @return a list of books
     */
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

    /**
     * Updates the current page of a specified book in the user's library
     * @param ISBN - unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @param current_page - new page number to be set
     * @return true if the update was successful, false otherwise
     */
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


    /**
     * Updates the favorite status of a specified book in the user's library
     * @param isFavorite - status to set (0 for not favorite, 1 for favorite)
     * @param ISBN - unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @return true if the update was successful, false if the update failed or if the isFavorite value is invalid
     */
    boolean updateFavorite(int isFavorite, long ISBN, String current_user) {
        if(isFavorite > 1 || isFavorite < 0){
            return false;
        }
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
    /**
     * Updates the reading status of a specified book in the user's library
     * @param readingStatus - The new reading status to be set
     * @param ISBN - Unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @return true if the update was successful, false otherwise
     */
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

    /**
     * Updates all rating categories for a book in the user's library using a Rating object
     * @param rating - Rating object containing all rating values and identification data
     * @return true if the update was successful, false otherwise
     */
    boolean updateRating(Rating rating) {

        String SQLQuery = """
                UPDATE userbook
                SET romance_rating = ?,
                    fun_rating = ?,
                    fantasy_rating = ?,
                    thriller_rating = ?,
                    educational_rating = ?,
                    originality_rating = ?
                WHERE isbn = ? AND num_user = ?;
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setInt(1,rating.getRomance_rating());
            pstmt.setInt(2, rating.getFun_rating());
            pstmt.setInt(3, rating.getFantasy_rating());
            pstmt.setInt(4, rating.getThriller_rating());
            pstmt.setInt(5, rating.getEducational_rating());
            pstmt.setInt(6, rating.getOriginal_rating());
            pstmt.setLong(7, rating.getBook_isbn());
            pstmt.setInt(8, rating.getIdUser());
            int rows_updated = pstmt.executeUpdate();
            return rows_updated > 0;
        } catch (SQLException ex) {
            return false;
        }

    }


    /**
     * Updates the start Reading date of reading for a specified book in the user's library
     * @param ISBN - Unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @param date_started - Date when the user started reading the book
     * @return true if the update was successful, false otherwise
     */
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
    /**
     * Updates the completion date for a specified book in the user's library
     * @param ISBN - Unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @param date_finished - Date when the user finished reading the book
     * @return true if the update was successful, false otherwise
     */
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

    /**
     * Retrieves the reading status of a specified book in the user's library
     * @param ISBN - Unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @return ReadingStatus object if found, null otherwise
     */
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

    /**
     * Removes a book from the user's library
     * @param ISBN - Unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @return true if the book was successfully removed, false otherwise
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

    /**
     * Retrieves detailed information about a book in the user's library including ReadingStatus ratings,preferences,...
     * @param ISBN - Unique identifier of the book
     * @param current_user - Username of the logged-in user
     * @return Optional containing the UserBook with all user-specific data if found, empty Optional otherwise
     */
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
                String date_end= result.getString("date_finished");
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
