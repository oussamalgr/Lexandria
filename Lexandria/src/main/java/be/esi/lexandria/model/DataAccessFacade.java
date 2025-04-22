package be.esi.lexandria.model;


import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Comment;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.*;

import java.util.List;
import java.util.Optional;

public class DataAccessFacade {

    private UserBookRepository userBookRepository;
    private UserManager userManager;
    private BookRepository bookRepository;
    private CommentRepository commentRepository;
    private RatingRepository ratingRepository;

    public DataAccessFacade() {
        this.bookRepository = new BookRepository();
        this.userManager = new UserManager();
        this.commentRepository = new CommentRepository();
        this.ratingRepository = new RatingRepository();

    }

    public boolean login(String username, String password) {
        boolean isConnected = userManager.authenticate(username, password);
        if(isConnected){
            userBookRepository = new UserBookRepository();
        }
        return isConnected;
    }

    public void logout() {
         userManager.logout();
    }

    public boolean register(String username, String password) {
        return userManager.register(username, password);
    }



    public Book findUserBookbyISBN(long isbn){
        return userBookRepository.findByID(isbn).get();
    }

    public boolean saveBook(UserBook book){
        return userBookRepository.save(book);
    }

    public List<Book> findBookByAuthor(String author){
        return bookRepository.findByAuthor(author);
    }


    public ReadingStatus get_statut(long isbn){
        return userBookRepository.get_status(isbn);
    }

    public boolean updateStatut(long isbn,ReadingStatus status){
        return userBookRepository.updateStatus(status, isbn);
    }


    public boolean delete_book_from_user_library(long isbn){
        return userBookRepository.delete(isbn);
    }


    public Optional<Book> findByID(long isbn){
        return userBookRepository.findByID(isbn);
    }


    public List<Comment> findAllCommentByISBN(long isbn){
        return commentRepository.findAllbyISBN(isbn);
    }


    public boolean saveComment(Comment comment){
        return commentRepository.save(comment);
    }

    public boolean saveRate(Rating rating){
        return ratingRepository.save(rating);

    }
}

