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
    private int num_user;

    public UserBookRepository(int num_user) {
        Connection connection = ConnectionManager.getConnection();
        this.userBookDao = new UserBookDao(connection);
        this.bookCache = new ConcurrentHashMap<>();
        this.num_user = num_user;
        loadCache();
    }

    UserBookRepository(UserBookDao userBookDao, int num_user) {
        this.userBookDao = Objects.requireNonNull(userBookDao, "bookDao is required");
        this.bookCache = new ConcurrentHashMap<>();
        this.num_user = num_user;
        loadCache();


    }

    private void loadCache() {
        userBookDao.findAll(num_user).forEach(book -> bookCache.put(book.isbn(), book));
    }

    public boolean save(UserBook userBook) {
        boolean saved = userBookDao.save(userBook);
        if (saved) {
            findByID(userBook.getIsbn()).ifPresent(book -> bookCache.put(book.isbn(), book));
        }
        return saved;
    }


    // Peut être utiliser pour récuperer la date, current_page etc...
    public Optional<UserBook> findUserBookByID(long ISBN){
        return  userBookDao.findUserBookByID(ISBN,num_user);
    }



    public Optional<Book> findByID(long ISBN) {
        return Optional.ofNullable(bookCache.get(ISBN)).or(() -> userBookDao.findByID(ISBN, num_user));
    }

    public boolean updateStatus(ReadingStatus status, long isbn) {
        return userBookDao.updateStatus(status, isbn, num_user);

    }

    public boolean updateFavorite(int isFavorite, long isbn) {
        return userBookDao.updateFavorite(isFavorite, isbn, num_user);
    }

    public boolean updateCurrentPage(long isbn, int currentPage) {

        return  userBookDao.updateCurrentPage(isbn, num_user, currentPage);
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
    public List<Book> findByTitle(String title){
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

    /*



    public int get_current_page(long ISBN) {
        return userBookDao.get_current_page(ISBN, num_user);
    }

 */
    public List<Book> findFavoriteBooks() {
        return userBookDao.findFavoriteBooks(num_user);
    }

    public boolean update_date_started(long ISBN, int num_user, LocalDate date_started) {
        return  userBookDao.update_date_started(ISBN, num_user, date_started);
    }

    public boolean update_date_finished(long ISBN, int num_user, LocalDate date_finished) {
        return userBookDao.update_date_finished(ISBN, num_user, date_finished);
    }


    public boolean delete(long ISBN, int num_user) {
        boolean isDeleted = userBookDao.delete(ISBN, num_user);
        if (isDeleted) {
            bookCache.remove(ISBN);
        }
        return isDeleted;
    }


    public void close() {
        ConnectionManager.close();
    }


}
