package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Rating;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
        return ratingDAO.save(rating);
    }
    // todo problématique de pas pouvoir mettre le nouveau rating dans le cache directement en récupérant
    // todo l'id autogénéré retourné par userDao.save()

    List<Rating> findAll() {
        return new ArrayList<>(ratingCache.values());
    }

    private void loadCache() {
        ratingDAO.findAll().forEach(
                rating -> ratingCache.put(rating.getBook_isbn(), rating)
        );
    }
    // todo problématique car on aura plusieurs fois le même isbn pour des clés différentes

    private void close() {
        ConnectionManager.close();
    }

    /*
    public findById(long id) : Rating
    default delete(long id) : boolean
    default ratingRecommandations : List<Book>
    */
}
