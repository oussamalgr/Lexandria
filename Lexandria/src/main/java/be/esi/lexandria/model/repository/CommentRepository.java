package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Comment;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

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

    public Comment findById(int id) {
        Comment comment = commentCache.get(id);
        if (comment == null) {
            comment = commentDAO.findById(id);
            if (comment != null) {
                commentCache.put(id, comment);
            }
        }
        return comment;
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

    private void close() {
        ConnectionManager.close();
    }
}
