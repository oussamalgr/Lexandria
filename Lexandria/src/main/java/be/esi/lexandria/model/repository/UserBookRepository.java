package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * The {@code UserBookRepository} class manages user-specific book data,
 * providing methods to categorize and cache books based on their reading status
 * (e.g., finished, to-read, in-progress, abandoned, and favorite) and more.
 * It interacts with the {@link UserBookDao} for database operations and uses caching
 * to reduce database queries and improve performance.
 */
public class UserBookRepository {
    private final UserBookDao userBookDao;
    private final Map<Long, Book> bookCache;
    private final Map<Long, Book> finishedBookCache;
    private final Map<Long, Book> toReadBookCache;
    private final Map<Long, Book> inProgressCache;
    private final Map<Long, Book> abandonnedBookCache;
    private final Map<Long, Book> favoriteCache;
    private String current_user;


    /**
     * Constructs a {@code UserBookRepository} instance, initializing the necessary
     * data access objects, caches, and loading the user's book data into memory.
     */
    UserBookRepository() {
        this.current_user = UserManager.getUsername();
        Connection connection = ConnectionManager.getConnection();
        this.userBookDao = new UserBookDao(connection);
        this.bookCache = new ConcurrentHashMap<>();
        this.finishedBookCache = new ConcurrentHashMap<>();
        this.toReadBookCache = new ConcurrentHashMap<>();
        this.inProgressCache = new ConcurrentHashMap<>();
        this.abandonnedBookCache = new ConcurrentHashMap<>();
        this.favoriteCache = new ConcurrentHashMap<>();
        loadCache();
    }


    /**
     * Constructor intended to be used only for testing purposes.
     * <p>
     * Allows injection of a mock or custom {@code UserBookDao} for unit testing scenarios.
     *
     * @param userBookDao the data access object to be used in test context
     */
    UserBookRepository(UserBookDao userBookDao) {
        this.userBookDao = Objects.requireNonNull(userBookDao, "userbookDao is required");
        this.bookCache = new ConcurrentHashMap<>();
        this.finishedBookCache = new ConcurrentHashMap<>();
        this.toReadBookCache = new ConcurrentHashMap<>();
        this.inProgressCache = new ConcurrentHashMap<>();
        this.abandonnedBookCache = new ConcurrentHashMap<>();
        this.favoriteCache = new ConcurrentHashMap<>();
        this.current_user = "oussama";

        loadCache();

    }

    private void loadCache() {
        userBookDao.findAll(current_user).forEach(book -> bookCache.put(book.isbn(), book));
        userBookDao.findFavoriteBooks(current_user).forEach(book -> favoriteCache.put(book.isbn(), book));
        userBookDao.findAbandonedBooks(current_user).forEach(book -> abandonnedBookCache.put(book.isbn(), book));
        userBookDao.findInProgressBooks(current_user).forEach(book -> inProgressCache.put(book.isbn(), book));
        userBookDao.findToReadBooks(current_user).forEach(book -> toReadBookCache.put(book.isbn(), book));
        userBookDao.findFinishedBooks(current_user).forEach(book -> finishedBookCache.put(book.isbn(), book));

    }

    /**
     * Saves a userbook to the database and updates the cache if successful
     * @param userBook - The userbook object to be saved
     * @return true if the userbook was successfully saved, false otherwise
     * @see UserBookDao#save(UserBook)
     */
    boolean save(UserBook userBook) {
        boolean saved = userBookDao.save(userBook);
        if (saved) {
            findByID(userBook.getIsbn()).ifPresent(book -> bookCache.put(book.isbn(), book));
        }
        return saved;
    }


    /**
     * Retrieves detailed information about a book in the current user's library
     * @param ISBN - Unique identifier of the book
     * @return Optional containing the UserBook with all user-specific data if found, empty Optional otherwise
     * @see UserBookDao#findUserBookByID(long, String)
     */
    Optional<UserBook> findUserBookByID(long ISBN) {
        return userBookDao.findUserBookByID(ISBN, current_user);
    }

    /**
     * @see UserBookDao#findByID(long, String)
     */
    Optional<Book> findByID(long ISBN) {
        return Optional.ofNullable(bookCache.get(ISBN)).or(() -> userBookDao.findByID(ISBN, current_user));
    }


    /**
     * Updates the reading status of a book and manages the appropriate cache updates
     * @param status - The new reading status to be set
     * @param isbn - Unique identifier of the book
     * @return true if the status was successfully updated, false otherwise
     * @see UserBookDao#updateStatus(ReadingStatus, long, String)
     */
    boolean updateStatus(ReadingStatus status, long isbn) {
        ReadingStatus oldStatus = userBookDao.getStatus(isbn, current_user);
        boolean isUpdated = userBookDao.updateStatus(status, isbn, current_user);
        if (isUpdated) {
            switch (oldStatus) {
                case TO_READ -> toReadBookCache.remove(isbn);
                case FINISHED -> finishedBookCache.remove(isbn);
                case ABANDONED -> abandonnedBookCache.remove(isbn);
                case IN_PROGRESS -> inProgressCache.remove(isbn);
            }
            switch (status) {
                case TO_READ -> findByID(isbn).ifPresent(book -> toReadBookCache.put(book.isbn(), book));
                case FINISHED -> findByID(isbn).ifPresent(book -> finishedBookCache.put(book.isbn(), book));
                case ABANDONED -> findByID(isbn).ifPresent(book -> abandonnedBookCache.put(book.isbn(), book));
                case IN_PROGRESS -> findByID(isbn).ifPresent(book -> inProgressCache.put(book.isbn(), book));
            }
        }

        return isUpdated;

    }

    /**
     * Updates the favorite status of a book and manages the favorite cache update
     * @param isFavorite - Status to set (0 for not favorite, 1 for favorite)
     * @param isbn - Unique identifier of the book
     * @return true if the favorite status was successfully updated, false otherwise
     * @see UserBookDao#updateFavorite(int, long, String)
     */
    boolean updateFavorite(int isFavorite, long isbn) {
        boolean isUpdated = userBookDao.updateFavorite(isFavorite, isbn, current_user);
        if (isUpdated) {
            findByID(isbn).ifPresent(book -> favoriteCache.put(book.isbn(), book));
        }
        return isUpdated;
    }


    /**
     * Updates the current page of a book in the user's reading progress
     * @param isbn - Unique identifier of the book
     * @param currentPage - New page number to be set
     * @return true if the page was successfully updated, false otherwise
     * @see UserBookDao#updateCurrentPage(long, String, int)
     */
    boolean updateCurrentPage(long isbn, int currentPage) {
        return userBookDao.updateCurrentPage(isbn, current_user, currentPage);
    }

    /**
     * Updates the ratings for a book with various category scores
     * @param rating - Rating object containing all rating values and identification data
     * @return true if the ratings were successfully updated, false otherwise
     * @see UserBookDao#updateRating(Rating)
     */
    boolean updateRating(Rating rating) {
        return userBookDao.updateRating(rating);
    }

    /**
     * Retrieves all books from the cache
     * @return List of all books currently stored in the cache
     */
    List<Book> findAll() {
        return new ArrayList<>(bookCache.values());
    }


    /*


    List<Book> findByTitle(String title) {
        return bookCache.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }
 */

    /**
     * Searches for books by a specific author in the cache
     * @param author - Name or partial name of the author to search for (case-insensitive)
     * @return List of books whose author names contain the search string
     */
    List<Book> findByAuthor(String author) {
        return bookCache.values().stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all books marked with "TO_READ" status from the cache
     * @return List of books the user intends to read
     */
    List<Book> findToReadBooks() {
        return new ArrayList<>(toReadBookCache.values());
    }
    /**
     * Retrieves all books marked with "FINISHED" status from the cache
     * @return List of books the user has completed reading
     */
    List<Book> findFinishedBooks() {
        return new ArrayList<>(finishedBookCache.values());
    }


    /**
     * Retrieves all books marked with "ABANDONED" status from the cache
     * @return List of books the user has stopped reading
     */
    List<Book> findAbandonedBooks() {
        return new ArrayList<>(abandonnedBookCache.values());
    }

    /**
     * Retrieves all books marked with "IN_PROGRESS" status from the cache
     * @return List of books the user is currently reading
     */
    List<Book> findInProgressBooks() {
        return new ArrayList<>(inProgressCache.values());
    }

    /*



    public int get_current_page(long ISBN) {
        return userBookDao.get_current_page(ISBN, num_user);
    }

 */
    /**
     * Retrieves all books marked as favorite from the cache
     * @return List of the user's favorite books
     */
    List<Book> findFavoriteBooks() {
        return new ArrayList<>(favoriteCache.values());
    }


    /**
     * Updates the date when the user started reading a book
     * @param ISBN - Unique identifier of the book
     * @param date_started - Date when the user started reading the book
     * @return true if the date was successfully updated, false otherwise
     * @see UserBookDao#update_date_started(long, String, LocalDate)
     */
    boolean update_date_started(long ISBN, LocalDate date_started) {
        return userBookDao.update_date_started(ISBN, current_user, date_started);
    }

    /**
     * Updates the date when the user finished reading a book
     * @param ISBN - Unique identifier of the book
     * @param date_finished - Date when the user completed reading the book
     * @return true if the date was successfully updated, false otherwise
     * @see UserBookDao#update_date_finished(long, String, LocalDate)
     */
    boolean update_date_finished(long ISBN, LocalDate date_finished) {
        return userBookDao.update_date_finished(ISBN, current_user, date_finished);
    }

    /**
     * Removes a book from the user's library and clears it from all caches
     * @param ISBN - Unique identifier of the book
     * @return true if the book was successfully deleted, false otherwise
     * @see UserBookDao#delete(long, String) - Delegates the actual deletion operation to this method
     */
    boolean delete(long ISBN) {
        boolean isDeleted = userBookDao.delete(ISBN, current_user);
        if (isDeleted) {
            deleteBooksFromCache(ISBN);
        }
        return isDeleted;
    }

    private void deleteBooksFromCache(long ISBN) {
        bookCache.remove(ISBN);
        favoriteCache.remove(ISBN);
        inProgressCache.remove(ISBN);
        toReadBookCache.remove(ISBN);
        abandonnedBookCache.remove(ISBN);
        finishedBookCache.remove(ISBN);

    }

    /**
     * Closes the database connection
     * @see ConnectionManager#close()
     */
    public void close() {
        ConnectionManager.close();
    }


    /**
     * Retrieves the reading status of a specific book in the user's library
     * @param isbn - Unique identifier of the book
     * @return ReadingStatus object representing the current reading status, or null if not found
     * @see UserBookDao#getStatus(long, String)
     */
    ReadingStatus get_status(long isbn) {
        return userBookDao.getStatus(isbn, current_user);
    }

}
