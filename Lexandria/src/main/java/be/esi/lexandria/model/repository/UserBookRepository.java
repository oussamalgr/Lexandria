package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;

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
    private int num_user;

    public UserBookRepository(int num_user) {
        Connection connection = ConnectionManager.getConnection();
        this.userBookDao = new UserBookDao(connection);
        this.bookCache = new ConcurrentHashMap<>();
        this.finishedBookCache = new ConcurrentHashMap<>();
        this.toReadBookCache = new ConcurrentHashMap<>();
        this.inProgressCache = new ConcurrentHashMap<>();
        this.abandonnedBookCache = new ConcurrentHashMap<>();
        this.favoriteCache = new ConcurrentHashMap<>();
        this.num_user = num_user;
        loadCache();
    }

    UserBookRepository(UserBookDao userBookDao, int num_user) {
        this.userBookDao = Objects.requireNonNull(userBookDao, "bookDao is required");
        this.bookCache = new ConcurrentHashMap<>();
        this.num_user = num_user;
        this.finishedBookCache = new ConcurrentHashMap<>();
        this.toReadBookCache = new ConcurrentHashMap<>();
        this.inProgressCache = new ConcurrentHashMap<>();
        this.abandonnedBookCache = new ConcurrentHashMap<>();
        this.favoriteCache = new ConcurrentHashMap<>();
        loadCache();


    }

    private void loadCache() {
        userBookDao.findAll(num_user).forEach(book -> bookCache.put(book.isbn(), book));
        userBookDao.findFavoriteBooks(num_user).forEach(book -> favoriteCache.put(book.isbn(), book));
        userBookDao.findAbandonedBooks(num_user).forEach(book -> abandonnedBookCache.put(book.isbn(), book));
        userBookDao.findInProgressBooks(num_user).forEach(book -> inProgressCache.put(book.isbn(), book));
        userBookDao.findToReadBooks(num_user).forEach(book -> toReadBookCache.put(book.isbn(), book));
        userBookDao.findFinishedBooks(num_user).forEach(book -> finishedBookCache.put(book.isbn(), book));

    }

    public boolean save(UserBook userBook) {
        boolean saved = userBookDao.save(userBook);
        if (saved) {
            findByID(userBook.getIsbn()).ifPresent(book -> bookCache.put(book.isbn(), book));
        }
        return saved;
    }


    // Peut être utiliser pour récuperer la date, current_page etc...
    public Optional<UserBook> findUserBookByID(long ISBN) {
        return userBookDao.findUserBookByID(ISBN, num_user);
    }


    public Optional<Book> findByID(long ISBN) {
        return Optional.ofNullable(bookCache.get(ISBN)).or(() -> userBookDao.findByID(ISBN, num_user));
    }

    public boolean updateStatus(ReadingStatus status, long isbn) {
        ReadingStatus oldStatus = userBookDao.getStatus(isbn, num_user);
        boolean isUpdated = userBookDao.updateStatus(status, isbn, num_user);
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

    public boolean updateFavorite(int isFavorite, long isbn) {
        boolean isUpdated = userBookDao.updateFavorite(isFavorite, isbn, num_user);
        if (isUpdated) {
            findByID(isbn).ifPresent(book -> favoriteCache.put(book.isbn(), book));
        }
        return isUpdated;
    }

    public boolean updateCurrentPage(long isbn, int currentPage) {

        return userBookDao.updateCurrentPage(isbn, num_user, currentPage);
    }

    public boolean updateRating(long isbn, int romance, int fun, int fantasy, int thriller, int educational, int originality) {
        return userBookDao.updateRating(isbn, num_user, romance, fun, fantasy, thriller, educational, originality);
    }


    public List<Book> findAll() {
        return new ArrayList<>(bookCache.values());
    }

    /*


    public List<Book> findByTitle(String title) {
        return userBookDao.findByTitle(title, num_user);
    }
     */
    public List<Book> findByTitle(String title) {
        return bookCache.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());
    }


    public List<Book> findByAuthor(String author) {
        return bookCache.values().stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Book> findToReadBooks() {
        return new ArrayList<>(toReadBookCache.values());


    }

    public List<Book> findFinishedBooks() {
        return new ArrayList<>(finishedBookCache.values());
    }

    public List<Book> findAbandonedBooks() {
        return new ArrayList<>(abandonnedBookCache.values());
    }

    public List<Book> findInProgressBooks() {
        return new ArrayList<>(inProgressCache.values());
    }

    /*



    public int get_current_page(long ISBN) {
        return userBookDao.get_current_page(ISBN, num_user);
    }

 */
    public List<Book> findFavoriteBooks() {
        return new ArrayList<>(favoriteCache.values());
    }

    public boolean update_date_started(long ISBN, int num_user, LocalDate date_started) {
        return userBookDao.update_date_started(ISBN, num_user, date_started);
    }

    public boolean update_date_finished(long ISBN, int num_user, LocalDate date_finished) {
        return userBookDao.update_date_finished(ISBN, num_user, date_finished);
    }


    public boolean delete(long ISBN, int num_user) {
        boolean isDeleted = userBookDao.delete(ISBN, num_user);
        if (isDeleted) {
            deleteBooksFromCache(ISBN);
        }
        return isDeleted;
    }

    private void deleteBooksFromCache(long ISBN){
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

    public ReadingStatus get_status(long isbn) {
        return userBookDao.getStatus(isbn, num_user);
    }


}
