package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BookRepository {

    private final BookDao bookDao;
    private final Map<Long, Book> bookCache;

    // todo
    public BookRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.bookDao = new BookDao(connection);
        this.bookCache = new ConcurrentHashMap<>();
        loadCache();
    }

    BookRepository(BookDao bookDao) {
        this.bookDao = Objects.requireNonNull(bookDao, "bookDao is required");
        this.bookCache = new ConcurrentHashMap<>();
        loadCache();
    }

    private void loadCache() {
        bookDao.findAll().forEach(book -> bookCache.put(book.isbn(), book));
    }

    // todo
    public boolean save(Book book) {
        if (bookDao.save(book)) {
            bookCache.put(book.isbn(), book);
            return true;
        }
        return false;
    }

    // todo
    public List<Book> findAll() {
        return new ArrayList<>(bookCache.values());
    }

    List<Book> findByAuthor(String author) {
        return bookDao.findByAuthor(author);
    }

    List<Book> findByTitle(String title) {
        return bookDao.findByTitle(title);
    }

    // todo
    public Optional<Book> findByID(long ISBN) {
        return Optional.ofNullable(bookCache.get(ISBN)).or(() -> bookDao.findByID(ISBN));
    }

    boolean delete(long ISBN) {
        if (bookDao.delete(ISBN)) {
            bookCache.remove(ISBN);
            return true;
        }
        return false;
    }

    public List<Book> findByAuthorAndTitle(String author, String title) {
        return bookDao.findByAuthorAndTitle(author, title);
    }

    public void close() {
        ConnectionManager.close();
    }

}

