package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.login.UserManager;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * The RatingRepository class acts as an intermediary between the application's business logic
 * and the database for managing ratings associated with books. It provides methods to store,
 * retrieve, delete, and manage ratings using a cache and the RatingDAO for database operations.
 */
public class RatingRepository {
    private final Map<Long, Rating> ratingCache;
    private final RatingDAO ratingDAO;

    /**
     * Default constructor that initializes the RatingRepository with a connection
     * to the database and loads the initial ratings into the cache.
     */
    RatingRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.ratingDAO = new RatingDAO(connection);
        this.ratingCache = new ConcurrentHashMap<>();
        loadCache();
    }
    /**
     * Constructor used for testing purposes. Allows the injection of a custom RatingDAO.
     *
     * @param ratingDAO the RatingDAO instance used for interacting with the database
     */
    RatingRepository(RatingDAO ratingDAO) {
        this.ratingDAO = Objects.requireNonNull(ratingDAO, "UserDAO is required");
        this.ratingCache = new ConcurrentHashMap<>();
        loadCache();
    }

    /**
     * Saves a rating for a book in the database. If the rating is new, it is inserted,
     * otherwise, it is updated. The rating is also added to the cache.
     *
     * @param rating the Rating object to save
     * @return true if the rating was successfully saved, false otherwise
     * @see RatingDAO#save(Rating)
     */
    boolean save(Rating rating) {
        long isbn = ratingDAO.save(rating);
        boolean result = false;
        if (isbn != 0) {
            ratingCache.put(
                    isbn, new Rating(isbn, rating.getRomance_rating(), rating.getThriller_rating(),
                            rating.getFantasy_rating(), rating.getFun_rating(), rating.getEducational_rating(),
                            rating.getOriginal_rating(), UserManager.getUserId()
            ));
            result = true;
        }
        return result;
    }

    /**
     * Finds all ratings for a given book (identified by its ISBN) from the cache.
     *
     * @param isbn the ISBN of the book whose ratings are to be retrieved
     * @return a list of Rating objects associated with the given book
     */
    List<Rating> findById(long isbn) {
        return ratingCache.values().stream()
                .filter(rating -> rating.getBook_isbn() == isbn)
                .collect(Collectors.toList());
    }



    /**
     * Deletes a rating from the database and from the cache based on the ISBN of the book.
     *
     * @param isbn the ISBN of the book whose rating is to be deleted
     * @return true if the rating was successfully deleted, false otherwise
     */
    boolean delete(long isbn) {
        boolean result = ratingDAO.delete(isbn);
        if (result) {
            ratingCache.remove(isbn);
        }
        return result;
    }

    private void loadCache() {
        ratingDAO.findAll().forEach(
                rating -> ratingCache.put(rating.getBook_isbn(), rating)
        );
    }



    private void close() {
        ConnectionManager.close();
    }



}

