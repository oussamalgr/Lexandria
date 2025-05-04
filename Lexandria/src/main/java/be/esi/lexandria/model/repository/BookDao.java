package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;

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
 * Data Access Object (DAO) for managing books in the database.
 * Provides methods for performing operations on book data.
 */
public class BookDao {

    private Connection connection;
    private DateTimeFormatter formatter;

    /**
     * Constructs a new BookDao with a given database connection.
     * Initializes the connection and the date formatter used for parsing dates.
     *
     * @param connection the database connection to be used for SQL queries
     */
    public BookDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection required");
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    }

    /**
     * Retrieves a book from the database using its ID (ISBN).
     * Executes a query to find the book and returns it if found.
     *
     * @param ISBN the unique identifier of the book
     * @return an Optional containing the book if found, otherwise Optional.empty()
     */
    Optional<Book> findByID(long ISBN) {
        String SQLQuery = "SELECT * FROM books WHERE isbn = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
            pstmt.setLong(1, ISBN);
            ResultSet result = pstmt.executeQuery();
            {
                if(!result.next()){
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

                String date_added = result.getString("added_date");
                date_added = date_added.substring(0, 10);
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
     * Saves a book to the database if it does not already exist.
     * Checks for an existing book by ISBN before inserting a new record.
     *
     * @param book the book to save
     * @return true if the book was successfully saved, false if it already exists or an error occurred
     */
    boolean save(Book book) {
        if (findByID(book.isbn()).isPresent()) {
            return false;
        }

        String SQLQuery = """
                INSERT INTO books
                    (isbn,title,author,description,total_pages,cover_images,publishers,publish_date, added_date)
                    VALUES(?,?,?,?,?,?,?,?, ?)
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setLong(1, book.isbn());
            pstmt.setString(2, book.title());
            pstmt.setString(3, book.author());
            pstmt.setString(4, book.summary());
            pstmt.setInt(5, book.nbPages());
            pstmt.setString(6, book.image());
            pstmt.setString(7, book.publishers());
            String publish_date = formatter.format(book.publishDate());
            pstmt.setString(8, publish_date);
            String date_added = book.getAddedDate().toString().substring(0, 10);
            pstmt.setString(9, date_added);
            int rows_saved = pstmt.executeUpdate();
            return rows_saved > 0;
        } catch (SQLException ex) {
            System.out.println(ex);
            return false;
        }
    }


    /**
     * Deletes a book from the database using its ISBN.
     *
     * @param ISBN the unique identifier of the book to delete
     * @return true if the book was successfully deleted, false otherwise
     */
    boolean delete(long ISBN) {
        String SQLQuery = "DELETE FROM books where isbn = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery)) {
            pstmt.setLong(1, ISBN);
            int rows_deleted = pstmt.executeUpdate();
            return rows_deleted > 0;
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Retrieves all books stored in the database.
     *
     * @return a list of all books, or null if an error occurs
     */
    List<Book> findAll() {
        List<Book> allBooks = new ArrayList<>();
        String SQLQuery = "SELECT * FROM books";
        try (PreparedStatement pstmt = connection.prepareStatement(SQLQuery);
             ResultSet result = pstmt.executeQuery()) {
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
                allBooks.add(book);
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving books");
        }
        return allBooks;
    }



}
