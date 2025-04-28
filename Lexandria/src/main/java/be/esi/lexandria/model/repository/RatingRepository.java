package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.login.UserManager;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class RatingRepository {
    private final Map<Long, Rating> ratingCache;
    private final RatingDAO ratingDAO;

    RatingRepository() {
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
    //Modifier cette méthode pour qu'elle retourne ue list de rating puisque il peut y avoir plusieurs fois le même isbn dans la table
    Optional<Rating> findById(long isbn) {
        return Optional.ofNullable(ratingCache.get(isbn))
                .or(() -> ratingDAO.findById(isbn));
    }

    List<Rating> findAll() {
        return new ArrayList<>(ratingCache.values());
    }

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



    Optional<Rating> findRatingByIsbnandID(long isbn){
        return ratingCache.values().stream()
                .filter(rating -> rating.getBook_isbn() == isbn && rating.getIdUser() == UserManager.getUserId())
                .findFirst();
    }




    private void close() {
        ConnectionManager.close();
    }

    public List<Book> ratingRecommandations() {
        return ratingDAO.ratingRecommandations();
    }
}
