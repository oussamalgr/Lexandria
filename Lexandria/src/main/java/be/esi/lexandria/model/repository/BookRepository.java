package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BookRepository {

    private final BookDao bookDao;
    private final Map<Long, Book> bookCache;

    BookRepository() {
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

    boolean save(Book book) {
        if (bookDao.save(book)) {
            bookCache.put(book.isbn(), book);
            return true;
        }
        return false;
    }

    List<Book> findAll() {
        return new ArrayList<>(bookCache.values());
    }

    List<Book> findByAuthor(String author) {
        return bookCache.values().stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());


    }

    List<Book> findByTitle(String title) {
        return bookCache.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());

    }

    Optional<Book> findByID(long ISBN) {
        return Optional.ofNullable(bookCache.get(ISBN)).or(() -> bookDao.findByID(ISBN));
    }

    boolean delete(long ISBN) {
        if (bookDao.delete(ISBN)) {
            bookCache.remove(ISBN);
            return true;
        }
        return false;
    }

    List<Book> findByAuthorAndTitle(String author, String title) {
        return bookCache.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase())
                                && book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());
    }

    public void close() {
        ConnectionManager.close();
    }

}

