package be.esi.lexandria.model.repository;


import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Comment;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.*;

import java.time.LocalDate;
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

    public Optional<UserBook> findUserBookByID(long isbn){
        return userBookRepository.findUserBookByID(isbn);
    }

    public int getCurrentPage(long isbn) {
        Optional<UserBook> optionalUserBook = userBookRepository.findUserBookByID(isbn);

        return optionalUserBook.map(UserBook::getCurrent_page).orElse(0);
    }

    public List<Book> findAllUserBooks() {
        return userBookRepository.findAll();
    }



    /*

    public List<Book> findUserBookByTitle(String title) {
        return userBookRepository.findByTitle(title);
    }
 */
    public List<Book> findUserBookByAuhtor(String author) {
        return userBookRepository.findByAuthor(author);
    }


    public List<Book> findToReadBooks() {
        return userBookRepository.findToReadBooks();
    }

    public List<Book> findFinishedBooks() {
        return userBookRepository.findFinishedBooks();
    }

    public List<Book> findAbandonedBooks() {
        return userBookRepository.findAbandonedBooks();
    }

    public List<Book> findInProgressBooks() {
        return userBookRepository.findInProgressBooks();
    }

    public List<Book> findFavoriteBooks() {
        return userBookRepository.findFavoriteBooks();
    }

    public boolean saveUserBook(UserBook book){
        return userBookRepository.save(book);
    }

    public ReadingStatus get_status(long isbn){
        return userBookRepository.get_status(isbn);
    }

    public boolean updateStatus(long isbn,ReadingStatus status){
        return userBookRepository.updateStatus(status, isbn);
    }

    public boolean updateFavorite(int isFavorite, long isbn) {
        return userBookRepository.updateFavorite(isFavorite, isbn);
    }

    public boolean updateCurrentPage(long isbn, int currentPage) {
        return userBookRepository.updateCurrentPage(isbn, currentPage);
    }

    public boolean updateRating(long isbn, int romance, int fun, int fantasy, int thriller, int educational, int originality) {
        return userBookRepository.updateRating(isbn, romance, fun, fantasy, thriller, educational, originality);
    }
    
    public boolean update_date_started(long isbn, LocalDate date_started) {
        return userBookRepository.update_date_started(isbn, date_started);
    }

    public boolean update_date_finished(long isbn, LocalDate date_finished) {
        return userBookRepository.update_date_finished(isbn, date_finished);
    }

    public boolean delete_book_from_user_library(long isbn){
        return userBookRepository.delete(isbn);
    }

    public boolean saveBook(Book book) {
        return bookRepository.save(book);
    }

    public List<Book> findAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> findBookByTitle(String title) {
        return bookRepository.findByTitle(title);
    }

    public Optional<Book> findBookById(long isbn) {
        return bookRepository.findByID(isbn);
    }

    public List<Book> findBookByAuthor(String author){
        return bookRepository.findByAuthor(author);
    }

    public List<Book> findByAuthorAndTitle(String author, String title) {
        return bookRepository.findByAuthorAndTitle(author, title);
    }

    public boolean deleteBook(long isbn) {
        return bookRepository.delete(isbn);
    }

    public List<Comment> findAllCommentByISBN(long isbn){
        return commentRepository.findAllbyISBN(isbn);
    }

    public boolean saveComment(Comment comment){
        return commentRepository.save(comment);
    }

    public List<Comment> findAllComments() {
        return commentRepository.findAll();
    }

    public Optional<Comment> findCommentById(int id) {
        return commentRepository.findById(id);
    }

    public boolean deleteComment(int id) {
        return commentRepository.delete(id);
    }

    public boolean saveRate(Rating rating){
        return ratingRepository.save(rating);
    }

    public List<Rating> findRatingById(long isbn) {
        return ratingRepository.findById(isbn);
    }

    public boolean deleteRating(long isbn) {
        return ratingRepository.delete(isbn);
    }

    public LocalDate getStartedBookDate(long isbn){
        Optional<UserBook> optionalUserBook = userBookRepository.findUserBookByID(isbn);
        return optionalUserBook.map(UserBook::getDate_started).orElse(null);
    }

    public LocalDate getEndedBookDate(long isbn){
        Optional<UserBook> optionalUserBook = userBookRepository.findUserBookByID(isbn);
        return optionalUserBook.map(UserBook::getDate_finished).orElse(null);
    }
    public Optional<Rating> findByISBNandID(long isbn){
        return ratingRepository.findRatingByIsbnandID(isbn);
    }
}