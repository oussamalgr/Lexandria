package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Comment;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for managing comments. This class acts as an intermediary between the data access layer (DAO)
 * and the business logic, using an in-memory cache for faster access to comments.
 * Provides methods for CRUD operations on comment data.
 */
public class CommentRepository {
    private final Map<Integer, Comment> commentCache;
    private final CommentDAO commentDAO;

    /**
     * Constructs a new CommentRepository using a database connection from the ConnectionManager.
     * Initializes the in-memory cache and loads data from the database.
     */
    CommentRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.commentDAO = new CommentDAO(connection);
        this.commentCache = new ConcurrentHashMap<>();
        loadCache();
    }

    /**
     * Constructs a new CommentRepository for testing purposes.
     * Initializes the CommentDAO with the provided instance and sets up the comment cache.
     *
     * @param commentDAO the commentDAO instance to be used for data operations in tests
     */
    CommentRepository(CommentDAO commentDAO) {
        this.commentDAO = Objects.requireNonNull(commentDAO, "CommentDAO is required");
        this.commentCache = new ConcurrentHashMap<>();
        loadCache();
    }
    
    /**
     * Saves a comment to both the database and the in-memory cache.
     * If the comment is already present in the database, it is updated; otherwise, a new comment is inserted.
     *
     * @param comment the comment to be saved
     * @return true if the comment was successfully saved, false otherwise
     * @see CommentDAO#save(Comment)
     */
    boolean save(Comment comment) {
        int savedId = commentDAO.save(comment);
        if (savedId > 0) {
            Comment savedComment = new Comment(
                    savedId,
                    comment.getComment_text(),
                    comment.getComment_date(),
                    comment.getBook_isbn(),
                    comment.getNum_user()
            );
            commentCache.put(savedId, savedComment);
            return true;
        }
        return false;
    }
    /**
     * Retrieves all comments from the in-memory cache.
     *
     * @return a list of all comments in the cache
     */
    List<Comment> findAll() {
        return new ArrayList<>(commentCache.values());
    }

    /**
     * Retrieves a comment by its ID, first checking the in-memory cache. If not found in the cache,
     * it is retrieved from the database.
     *
     * @param id the ID of the comment to retrieve
     * @return an Optional containing the comment if found, or an empty Optional if not found
     * @see CommentDAO#findById(int) 
     */
    Optional<Comment> findById(int id) {
        return Optional.ofNullable(commentCache.get(id))
                .or(() -> commentDAO.findById(id));
    }


    /**
     * Deletes a comment by its ID from both the in-memory cache and the database.
     *
     * @param id the ID of the comment to delete
     * @return true if the comment was successfully deleted, false otherwise
     * @see CommentDAO#delete(int)
     */
    boolean delete(int id) {
        boolean result = commentDAO.delete(id);
        if (result) {
            commentCache.remove(id);
        }
        return result;
    }

    private void loadCache() {
        commentDAO.findAll().forEach(comment -> commentCache.put(comment.getId(), comment));
    }


    /**
     * Retrieves all comments for a specific book by its ISBN.
     *
     * @param isbn the ISBN of the book whose comments are to be retrieved
     * @return a list of comments associated with the specified ISBN
     */
    public List<Comment>findAllbyISBN(long isbn){
      return  commentDAO.findAllCommentOfISBN(isbn);
    }

    private void close() {
        ConnectionManager.close();
    }
}
