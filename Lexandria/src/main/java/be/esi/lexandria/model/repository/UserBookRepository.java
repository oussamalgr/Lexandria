package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class UserBookRepository {
    private final UserBookDao userBookDao;
    private final Map<Long, Book> bookCache;
    private final Map<Long, Book> finishedBookCache;
    private final Map<Long, Book> toReadBookCache;
    private final Map<Long, Book> inProgressCache;
    private final Map<Long, Book> abandonnedBookCache;
    private final Map<Long, Book> favoriteCache;
    private String current_user;

    // todo
    public UserBookRepository() {
        if(!UserManager.isAuthenticated()){
            throw new SecurityException("You are not connected");
        }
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
        this.current_user = "ousslgr";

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

    // todo
    public boolean save(UserBook userBook) {
        boolean saved = userBookDao.save(userBook);
        if (saved) {
            findByID(userBook.getIsbn()).ifPresent(book -> bookCache.put(book.isbn(), book));
        }
        return saved;
    }

    // todo
    // Peut être utiliser pour récuperer la date, current_page etc...
    public Optional<UserBook> findUserBookByID(long ISBN) {
        return userBookDao.findUserBookByID(ISBN, current_user);
    }

    // todo
    public Optional<Book> findByID(long ISBN) {
        return Optional.ofNullable(bookCache.get(ISBN)).or(() -> userBookDao.findByID(ISBN, current_user));
    }

    // todo
    public boolean updateStatus(ReadingStatus status, long isbn) {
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

    // todo
    public boolean updateFavorite(int isFavorite, long isbn) {
        boolean isUpdated = userBookDao.updateFavorite(isFavorite, isbn, current_user);
        if (isUpdated) {
            findByID(isbn).ifPresent(book -> favoriteCache.put(book.isbn(), book));
        }
        return isUpdated;
    }

    boolean updateCurrentPage(long isbn, int currentPage) {

        return userBookDao.updateCurrentPage(isbn, current_user, currentPage);
    }

    boolean updateRating(long isbn, int romance, int fun, int fantasy, int thriller, int educational, int originality) {
        return userBookDao.updateRating(isbn, current_user, romance, fun, fantasy, thriller, educational, originality);
    }

    // todo
    public List<Book> findAll() {
        return new ArrayList<>(bookCache.values());
    }

    /*


    public List<Book> findByTitle(String title) {
        return userBookDao.findByTitle(title, num_user);
    }
     */
    List<Book> findByTitle(String title) {
        return bookCache.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }


    List<Book> findByAuthor(String author) {
        return bookCache.values().stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());
    }

    List<Book> findToReadBooks() {
        return new ArrayList<>(toReadBookCache.values());
    }

    // todo
    public List<Book> findFinishedBooks() {
        return new ArrayList<>(finishedBookCache.values());
    }

    // todo
    public List<Book> findAbandonedBooks() {
        return new ArrayList<>(abandonnedBookCache.values());
    }

    // todo
    public List<Book> findInProgressBooks() {
        return new ArrayList<>(inProgressCache.values());
    }

    /*



    public int get_current_page(long ISBN) {
        return userBookDao.get_current_page(ISBN, num_user);
    }

 */

    // todo
    public List<Book> findFavoriteBooks() {
        return new ArrayList<>(favoriteCache.values());
    }

    boolean update_date_started(long ISBN, LocalDate date_started) {
        return userBookDao.update_date_started(ISBN, current_user, date_started);
    }

    boolean update_date_finished(long ISBN, LocalDate date_finished) {
        return userBookDao.update_date_finished(ISBN, current_user, date_finished);
    }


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


    public void close() {
        ConnectionManager.close();
    }

    // todo
    public ReadingStatus get_status(long isbn) {
        return userBookDao.getStatus(isbn, current_user);
    }

}
