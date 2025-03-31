package be.esi.lexandria.model.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T,K> {

    boolean save(T entity);
    boolean delete(K id);
    Optional<T> findById(K id);
    List<T> findByAuthor(String author);
    List<T> findByTitle(String title);
    List<T> findAll();
    List<T> findByAuthorAndTitle(String author,String title);
    List<T> findByPublishers(String publishers);
}
