package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserBookRepository {
    private final UserBookDao userBookDao;
    private final Map<Long, Book> bookCache;
    private final Map<Long, UserBook> userBookCache;
    private int num_user;

    public UserBookRepository(int num_user) {
        Connection connection = ConnectionManager.getConnection();
        this.userBookDao = new UserBookDao(connection);
        this.bookCache = new ConcurrentHashMap<>();
        this.userBookCache = new ConcurrentHashMap<>();
        this.num_user = num_user;
        loadCache();
    }

    UserBookRepository(UserBookDao userBookDao, int num_user) {
        this.userBookDao = Objects.requireNonNull(userBookDao, "bookDao is required");
        this.bookCache = new ConcurrentHashMap<>();
        this.userBookCache = new ConcurrentHashMap<>();
        this.num_user = num_user;
        loadCache();


    }

    private void loadCache() {
        userBookDao.findAll(num_user).forEach(book -> bookCache.put(book.isbn(), book));
        userBookDao.findAllLibrary(num_user).forEach(userBook -> userBookCache.put(userBook.getIsbn(), userBook));

    }

    public boolean save(UserBook userBook) {
        boolean saved = userBookDao.save(userBook);
        if (saved) {
            userBookDao.findByID(userBook.getIsbn(), num_user).ifPresent(book -> bookCache.put(book.isbn(), book));
            userBookCache.put(userBook.getIsbn(), new UserBook(userBook.getIsbn(), num_user));

        }
        return saved;
    }


    public Optional<UserBook> findByID(long ISBN) {
        return Optional.ofNullable(userBookCache.get(ISBN)).or(() -> userBookDao.findUserBookByID(ISBN, num_user));

    }

    public boolean updateStatus(ReadingStatus status, long isbn) {
        boolean updated = userBookDao.updateStatus(status, isbn, num_user);
        if (updated) {
            userBookDao.findUserBookByID(isbn, num_user).ifPresent(userBook -> userBookCache.put(isbn, userBook));

        }
        return updated;
    }

    public boolean updateFavorite(int isFavorite, long isbn) {
        boolean updated = userBookDao.updateFavorite(isFavorite, isbn, num_user);
        if (updated) {
            userBookDao.findUserBookByID(isbn, num_user).ifPresent(userBook -> userBookCache.put(isbn, userBook));

        }
        return updated;
    }

    public boolean updateCurrentPage(long isbn, int currentPage) {
        boolean updated = userBookDao.updateCurrentPage(isbn, num_user, currentPage);
        if (updated) {
            userBookDao.findUserBookByID(isbn, num_user).ifPresent(userBook -> userBookCache.put(isbn, userBook));
        }
        return updated;
    }

    public boolean updateRating(long isbn, int romance, int fun, int fantasy, int thriller, int educational, int originality) {
        boolean updated = userBookDao.updateRating(isbn, num_user, romance, fun, fantasy, thriller, educational, originality);
        if (updated) {
            userBookDao.findUserBookByID(isbn, num_user).ifPresent(userBook -> userBookCache.put(isbn, userBook));
        }
        return updated;
    }



    public List<Book> findAll() {
        return new ArrayList<>(bookCache.values());
    }

    public List<Book> findByTitle(String title) {
        return userBookDao.findByTitle(title, num_user);
    }


    public List<Book> findByAuthor(String author) {
        return userBookDao.findByAuthor(author, num_user);
    }

    public List<Book> findToReadBooks() {
        return userBookDao.findToReadBooks(num_user);
    }

    public List<Book> findFinishedBooks() {
        return userBookDao.findFinishedBooks(num_user);
    }

    public List<Book> findAbandonedBooks() {
        return userBookDao.findAbandonedBooks(num_user);
    }

    public List<Book> findInProgressBooks() {
        return userBookDao.findInProgressBooks(num_user);
    }

    public int get_current_page(long ISBN) {
        return userBookDao.get_current_page(ISBN, num_user);
    }


    public List<Book> findFavoriteBooks() {
        return userBookDao.findFavoriteBooks(num_user);

    }

    public boolean update_date_started(long ISBN, int num_user, LocalDate date_started) {
        boolean isUpdated = userBookDao.update_date_started(ISBN, num_user, date_started);
        if(isUpdated){
            userBookDao.findUserBookByID(ISBN, num_user).ifPresent(userBook -> userBookCache.put(ISBN, userBook));
        }
        return isUpdated;
    }

    public boolean update_date_finished(long ISBN, int num_user, LocalDate date_finished) {
        boolean isUpdated = userBookDao.update_date_finished(ISBN, num_user, date_finished);
        if(isUpdated){
            userBookDao.findUserBookByID(ISBN, num_user).ifPresent(userBook -> userBookCache.put(ISBN, userBook));
        }
        return isUpdated;
    }
    public LocalDate get_date_started(long ISBN, int num_user) {
        return userBookDao.get_date_started(ISBN, num_user);
    }

    public LocalDate get_date_finished(long ISBN, int num_user) {
        return userBookDao.get_date_finished(ISBN, num_user);
    }


    public boolean delete(long ISBN, int num_user) {
        boolean isDeleted = userBookDao.delete(ISBN, num_user);
        if(isDeleted){
            userBookCache.remove(ISBN);
            bookCache.remove(ISBN);
        }
        return isDeleted;
    }

    public void close() {
        ConnectionManager.close();
    }


}
