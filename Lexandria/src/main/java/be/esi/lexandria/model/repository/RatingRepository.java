package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RatingRepository {
    private Map<Long, Rating> ratingCache;
    private RatingDAO ratingDAO;

    public RatingRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.ratingDAO = new RatingDAO(connection);
        this.ratingCache = new ConcurrentHashMap<>();
        loadCache();
    }

    RatingRepository(RatingDAO ratingDAO) {
        this.ratingDAO = Objects.requireNonNull(ratingDAO, "UserDAO is required");
        this.ratingCache = new ConcurrentHashMap<>();
        loadCache();
    }

    public boolean save(Rating rating) {
        long isbn = ratingDAO.save(rating);
        boolean result = false;
        if (isbn != 0) {
            ratingCache.put(
                    isbn, new Rating(isbn, rating.getRomance_rating(), rating.getThriller_rating(),
                            rating.getFantasy_rating(), rating.getFun_rating(), rating.getEducational_rating(),
                            rating.getOriginal_rating()
            ));
            result = true;
        }
        return result;
    }

    public Rating findById(long isbn) {
        Rating rating = ratingCache.get(isbn);
        if (rating == null) {
            rating = ratingDAO.findById(isbn);
            if (rating != null) {
                ratingCache.put(isbn, rating);
            }
        }
        return rating;
    }

    List<Rating> findAll() {
        return new ArrayList<>(ratingCache.values());
    }

    public boolean delete(long isbn) {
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

    public List<Book> ratingRecommandations() {
        return ratingDAO.ratingRecommandations();
    }
}
