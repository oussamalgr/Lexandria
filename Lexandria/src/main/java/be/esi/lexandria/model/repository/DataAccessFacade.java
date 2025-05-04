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

/**
 * Facade for managing various data repositories and providing an easy-to-use interface for interacting with
 * books, comments, ratings, and user data. This class acts as an intermediary between the client code and
 * underlying repositories such as {@link BookRepository}, {@link UserManager}, {@link CommentRepository},
 * {@link RatingRepository}, and {@link UserBookRepository}.
 */
public class DataAccessFacade {

    private UserBookRepository userBookRepository;
    private UserManager userManager;
    private BookRepository bookRepository;
    private CommentRepository commentRepository;
    private RatingRepository ratingRepository;

    /**
     * Default constructor initializing the repositories.
     * It is used to set up the necessary repositories for data access.
     */
    public DataAccessFacade() {
        this.bookRepository = new BookRepository();
        this.userManager = new UserManager();
        this.commentRepository = new CommentRepository();
        this.ratingRepository = new RatingRepository();
    }

    /**
     * Constructor intended to be used only for testing purposes.
     * Allows injection of mock for unit testing scenarios.
     *
     */
    DataAccessFacade(BookRepository bookRepository,UserManager userManager,CommentRepository commentRepository,RatingRepository ratingRepository, UserBookRepository userBookRepository){
        this.bookRepository = bookRepository;
        this.userManager =  userManager;
        this.commentRepository = commentRepository;
        this.ratingRepository = ratingRepository;
        this.userBookRepository = userBookRepository;
    }

    /**
     * Authenticates a user based on the provided username and password.
     * Initializes {@link UserBookRepository} if login is successful.
     *
     * @param username the username of the user attempting to log in
     * @param password the password of the user attempting to log in
     * @return true if authentication is successful, false otherwise
     */
    public boolean login(String username, String password) {
        boolean isConnected = userManager.authenticate(username, password);
        if(isConnected){
            userBookRepository = new UserBookRepository();
        }
        return isConnected;
    }

    /**
     * Logs out the current authenticated user and performs necessary cleanup.
     */
    public void logout() {
         userManager.logout();
    }

    /**
     * Registers a new user with the provided username and password.
     *
     * @param username the desired username for the new user
     * @param password the password for the new user
     * @return true if registration is successful, false otherwise
     */
    public boolean register(String username, String password) {
        return userManager.register(username, password);
    }

    /**
     * Retrieves a {@link UserBook} entry based on the ISBN.
     *
     * @param isbn the ISBN of the book for which to find the {@link UserBook}
     * @return an Optional containing the {@link UserBook} if found, or an empty Optional if not found
     */
    public Optional<UserBook> findUserBookByID(long isbn){
        return userBookRepository.findUserBookByID(isbn);
    }

    /**
     * Retrieves the current page of a book for the logged-in user based on the ISBN.
     *
     * @param isbn the ISBN of the book for which to retrieve the current page
     * @return the current page number, or (0)if the book is not found or not in progress
     */
    public int getCurrentPage(long isbn) {
        Optional<UserBook> optionalUserBook = userBookRepository.findUserBookByID(isbn);

        return optionalUserBook.map(UserBook::getCurrent_page).orElse(0);
    }

    /**
     * Retrieves a list of all books in the user's library.
     *
     * @return a list of {@link Book} objects representing all user books
     */
    public List<Book> findAllUserBooks() {
        return userBookRepository.findAll();
    }

    /**
     * Retrieves a list of books marked as finished in the user's library.
     *
     * @return a list of {@link Book} objects representing finished books
     */
    public List<Book> findFinishedBooks() {
        return userBookRepository.findFinishedBooks();
    }
    /**
     * Retrieves a list of books marked as abandoned in the user's library.
     *
     * @return a list of {@link Book} objects representing abandoned books
     */
    public List<Book> findAbandonedBooks() {
        return userBookRepository.findAbandonedBooks();
    }

    /**
     * Retrieves a list of books marked as in progress in the user's library.
     *
     * @return a list of {@link Book} objects representing books in progress
     */
    public List<Book> findInProgressBooks() {
        return userBookRepository.findInProgressBooks();
    }

    /**
     * Retrieves a list of books marked as favorites in the user's library.
     *
     * @return a list of {@link Book} objects representing favorite books
     */
    public List<Book> findFavoriteBooks() {
        return userBookRepository.findFavoriteBooks();
    }


    /**
     * Saves a new or existing {@link UserBook} to the repository.
     *
     * @param book the {@link UserBook} object to save
     * @return true if the book is successfully saved, false otherwise
     */
    public boolean saveUserBook(UserBook book){
        return userBookRepository.save(book);
    }

    /**
     * Retrieves the reading status of a book for the logged-in user based on the ISBN.
     *
     * @param isbn the ISBN of the book for which to retrieve the reading status
     * @return the {@link ReadingStatus} of the book
     */
    public ReadingStatus get_status(long isbn){
        return userBookRepository.get_status(isbn);
    }

    /**
     * Updates the status of a book for the logged-in user based on the ISBN.
     *
     * @param isbn  the ISBN of the book to update
     * @param status the new {@link ReadingStatus} to set
     * @return true if the status is successfully updated, false otherwise
     */
    public boolean updateStatus(long isbn,ReadingStatus status){
        return userBookRepository.updateStatus(status, isbn);
    }

    /**
     * Updates the favorite status of a book for the logged-in user based on the ISBN.
     *
     * @param isFavorite the new favorite status (1 for favorite, 0 for not)
     * @param isbn the ISBN of the book to update
     * @return true if the favorite status is successfully updated, false otherwise
     */
    public boolean updateFavorite(int isFavorite, long isbn) {
        return userBookRepository.updateFavorite(isFavorite, isbn);
    }

    /**
     * Updates the current page of a book for the logged-in user based on the ISBN.
     *
     * @param isbn the ISBN of the book to update
     * @param currentPage the current page number to set
     * @return true if the current page is successfully updated, false otherwise
     */
    public boolean updateCurrentPage(long isbn, int currentPage) {
        return userBookRepository.updateCurrentPage(isbn, currentPage);
    }

    /**
     * Updates the rating of a book for the logged-in user.
     *
     * @param rating the {@link Rating} object to save
     * @return true if the rating is successfully saved, false otherwise
     */
    public boolean updateRating(Rating rating) {
        return userBookRepository.updateRating(rating);
    }

    /**
     * Updates the date the book was started for the logged-in user based on the ISBN.
     *
     * @param isbn the ISBN of the book to update
     * @param date_started the new start date to set
     * @return true if the start date is successfully updated, false otherwise
     */
    public boolean update_date_started(long isbn, LocalDate date_started) {
        return userBookRepository.update_date_started(isbn, date_started);
    }

    /**
     * Updates the date the book was finished for the logged-in user based on the ISBN.
     *
     * @param isbn the ISBN of the book to update
     * @param date_finished the new finish date to set
     * @return true if the finish date is successfully updated, false otherwise
     */
    public boolean update_date_finished(long isbn, LocalDate date_finished) {
        return userBookRepository.update_date_finished(isbn, date_finished);
    }


    /**
     * Deletes a book from the user's library based on the ISBN.
     *
     * @param isbn the ISBN of the book to delete
     * @return true if the book is successfully deleted, false otherwise
     */
    public boolean delete_book_from_user_library(long isbn){
        return userBookRepository.delete(isbn);
    }


    /**
     * Saves a new or existing book to the repository.
     *
     * @param book the {@link Book} object to save
     * @return true if the book is successfully saved, false otherwise
     */
    public boolean saveBook(Book book) {
        return bookRepository.save(book);
    }

    /**
     * Retrieves a list of all books available in the repository.
     *
     * @return a list of {@link Book} objects representing all books in the repository
     */
    public List<Book> findAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * Retrieves a {@link Book} by its ISBN.
     *
     * @param isbn the ISBN of the book to retrieve
     * @return an Optional containing the {@link Book} if found, or an empty Optional if not found
     */
    public Optional<Book> findBookById(long isbn) {
        return bookRepository.findByID(isbn);
    }
    /**
     * Retrieves a list of books by a specific author.
     *
     * @param author the name of the author to search for
     * @return a list of {@link Book} objects written by the specified author
     */
    public List<Book> findBookByAuthor(String author){
        return bookRepository.findByAuthor(author);
    }

    /**
     * Retrieves all comments associated with a book by its ISBN.
     *
     * @param isbn the ISBN of the book for which to retrieve comments
     * @return a list of {@link Comment} objects associated with the specified book
     */
    public List<Comment> findAllCommentByISBN(long isbn){
        return commentRepository.findAllbyISBN(isbn);
    }

    /**
     * Saves a new or existing {@link Comment} to the repository.
     *
     * @param comment the {@link Comment} object to save
     * @return true if the comment is successfully saved, false otherwise
     */
    public boolean saveComment(Comment comment){
        return commentRepository.save(comment);
    }


    /**
     * Saves a new or existing {@link Rating} to the repository.
     *
     * @param rating the {@link Rating} object to save
     * @return true if the rating is successfully saved, false otherwise
     */
    public boolean saveRate(Rating rating){
        return ratingRepository.save(rating);
    }



    /**
     * Retrieves the date when the book was started by the user based on the ISBN.
     *
     * @param isbn the ISBN of the book to retrieve the start date for
     * @return the start date of the book if available, or null if not found
     */
    public LocalDate getStartedBookDate(long isbn){
        Optional<UserBook> optionalUserBook = userBookRepository.findUserBookByID(isbn);
        return optionalUserBook.map(UserBook::getDate_started).orElse(null);
    }

    /**
     * Retrieves the date when the book was finished by the user based on the ISBN.
     *
     * @param isbn the ISBN of the book to retrieve the finish date for
     * @return the finish date of the book if available, or null if not found
     */
    public LocalDate getEndedBookDate(long isbn){
        Optional<UserBook> optionalUserBook = userBookRepository.findUserBookByID(isbn);
        return optionalUserBook.map(UserBook::getDate_finished).orElse(null);
    }

}