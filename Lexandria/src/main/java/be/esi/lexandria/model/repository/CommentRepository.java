package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Comment;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CommentRepository {
    private final Map<Integer, Comment> commentCache;
    private final CommentDAO commentDAO;

    public CommentRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.commentDAO = new CommentDAO(connection);
        this.commentCache = new ConcurrentHashMap<>();
        loadCache();
    }

    CommentRepository(CommentDAO commentDAO) {
        this.commentDAO = Objects.requireNonNull(commentDAO, "CommentDAO is required");
        this.commentCache = new ConcurrentHashMap<>();
        loadCache();
    }

    public boolean save(Comment comment) {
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

    public List<Comment> findAll() {
        return new ArrayList<>(commentCache.values());
    }

    public Optional<Comment> findById(int id) {
        return Optional.ofNullable(commentCache.get(id))
                .or(() -> commentDAO.findById(id));
    }

    public boolean delete(int id) {
        boolean result = commentDAO.delete(id);
        if (result) {
            commentCache.remove(id);
        }
        return result;
    }

    private void loadCache() {
        commentDAO.findAll().forEach(comment -> commentCache.put(comment.getId(), comment));
    }

    public List<Comment>findAllbyISBN(long isbn){
      return   commentCache.values().stream()
                .filter(comment -> comment.getBook_isbn() == isbn)
                .collect(Collectors.toList());
    }

    private void close() {
        ConnectionManager.close();
    }
}
