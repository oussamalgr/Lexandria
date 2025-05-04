package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for managing books, interacting with the BookDao.
 * Provides a cache mechanism to store books temporarily and optimize database queries.
 */
public class BookRepository {

    private final BookDao bookDao;
    private final Map<Long, Book> bookCache;

    /**
     * Constructs a new BookRepository and initializes the BookDao and book cache.
     * Establishes a database connection using the ConnectionManager, creates a BookDao instance,
     * and initializes a concurrent map for caching book data.
     * Additionally, it loads the cache with book data from the database.
     */
    BookRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.bookDao = new BookDao(connection);
        this.bookCache = new ConcurrentHashMap<>();
        loadCache();
    }

    /**
     * Constructs a new BookRepository for testing purposes.
     * Initializes the BookDao with the provided instance and sets up the book cache.
     *
     * @param bookDao the BookDao instance to be used for data operations in tests
     */
    BookRepository(BookDao bookDao) {
        this.bookDao = Objects.requireNonNull(bookDao, "bookDao is required");
        this.bookCache = new ConcurrentHashMap<>();
        loadCache();
    }

    private void loadCache() {
        bookDao.findAll().forEach(book -> bookCache.put(book.isbn(), book));
    }

    /**
     * Saves a book to the repository by delegating the save operation to the BookDao.
     * If the book is successfully saved in the database, it is also added to the cache.
     *
     * @param book the book to be saved
     * @return true if the book was successfully saved and cached, false otherwise
     * @see BookDao#save(Book)
     */
    boolean save(Book book) {
        if (bookDao.save(book)) {
            bookCache.put(book.isbn(), book);
            return true;
        }
        return false;
    }

    /**
     * Retrieves all the books using the cache
     * @return a list of books
     * @see BookDao#findAll()
     */
    List<Book> findAll() {
        return new ArrayList<>(bookCache.values());
    }


    /**
     * Finds books in the repository by the author's name.
     * Searches the book cache and returns a list of books whose author's name contains the given string (case-insensitive).
     *
     * @param author the name of the author to search for
     * @return a list of books that match the author's name
     */
    List<Book> findByAuthor(String author) {
        return bookCache.values().stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());
    }


    /**
     * Finds books in the repository by the title.
     * Searches the book cache and returns a list of books whose title contains the given string (case-insensitive).
     *
     * @param title the title of the book to search for
     * @return a list of books that match the title
     */
    List<Book> findByTitle(String title) {
        return bookCache.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());

    }

    /**
     * Finds a book in the repository by its ISBN.
     * First checks the 'book cache' for the book. If not found in the cache, it queries the database via the BookDao.
     *
     * @param ISBN the unique identifier of the book to search for
     * @return an Optional containing the book if found, otherwise Optional.empty()
     * @see BookDao#findByID(long)
     */
    Optional<Book> findByID(long ISBN) {
        return Optional.ofNullable(bookCache.get(ISBN)).or(() -> bookDao.findByID(ISBN));
    }

    /**
     * Deletes a book from the repository by its ISBN.
     * First, it attempts to delete the book from the database via the BookDao. 
     * If successful, it also removes the book from the cache.
     *
     * @param ISBN the unique identifier of the book to delete
     * @return true if the book was successfully deleted from both the database and cache, false otherwise
     * @see BookDao#delete(long) 
     */
    boolean delete(long ISBN) {
        if (bookDao.delete(ISBN)) {
            bookCache.remove(ISBN);
            return true;
        }
        return false;
    }

    /**
     * Finds books in the repository by both author and title.
     * Searches the book cache and returns a list of books whose title and author match the given strings (case-insensitive).
     *
     * @param author the name of the author to search for
     * @param title the title of the book to search for
     * @return a list of books that match both the author's name and the title
     */
    List<Book> findByAuthorAndTitle(String author, String title) {
        return bookCache.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase())
                                && book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());
    }


    private void close() {
        ConnectionManager.close();
    }

}

