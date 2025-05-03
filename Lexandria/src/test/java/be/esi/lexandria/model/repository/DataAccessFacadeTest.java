package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.*;
import be.esi.lexandria.model.login.UserManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataAccessFacadeTest {

    private UserManager userManagerMock;
    private UserBookRepository userBookRepositoryMock;
    private BookRepository bookRepositoryMock;
    private CommentRepository commentRepositoryMock;
    private RatingRepository ratingRepositoryMock;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final LocalDate randomDate = LocalDate.parse("2021-05-29",formatter);
    private final LocalDate randomDate1 = LocalDate.parse("2021-05-30",formatter);

    private Book book;
    private Book book2;
    private DataAccessFacade facade;

    @BeforeEach
    public void setup() {
        userManagerMock = mock(UserManager.class);
        userBookRepositoryMock = mock(UserBookRepository.class);
        bookRepositoryMock = mock(BookRepository.class);
        commentRepositoryMock = mock(CommentRepository.class);
        ratingRepositoryMock = mock(RatingRepository.class);

        facade = new DataAccessFacade(
                bookRepositoryMock,
                userManagerMock,
                commentRepositoryMock,
                ratingRepositoryMock,
                userBookRepositoryMock
        );

        book = new Book(
                1234567890123L,
                "Victor Hugo",
                "Les Misérables",
                "Un classique de la littérature française...",
                "https://image.url/les_miserables.jpg",
                1232,
                "Gallimard",
                randomDate,
                randomDate1
        );
        book2 = new Book(
                789654123L,
                "Albert Camus",
                "un titre",
                "Un résumé",
                "https://image.url/le_mythe.jpg",
                456,
                "Gallimard",
                randomDate,
                randomDate1
        );

    }


    @Test
    void testFindUserBookByID_Success(){
        System.out.println("testFindUserBookByID_Success");
        UserBook userBook = new UserBook(123L,111);
        when(userBookRepositoryMock.findUserBookByID(123L)).thenReturn(Optional.of(userBook));

        Optional<UserBook> result = facade.findUserBookByID(123L);
        assertTrue(result.isPresent());
        verify(userBookRepositoryMock,times(1)).findUserBookByID(123L);

    }

    @Test
    void testFindUserBookByID_NotFound() {
        System.out.println("testFindUserBookByID_NotFound");

        when(userBookRepositoryMock.findUserBookByID(999L)).thenReturn(Optional.empty());

        Optional<UserBook> result = facade.findUserBookByID(999L);

        assertFalse(result.isPresent());
        verify(userBookRepositoryMock, times(1)).findUserBookByID(999L);
    }





    @Test
    void test_logout(){
        System.out.println("test_logout");
        facade.logout();
        verify(userManagerMock,times(1)).logout();
    }

    @Test
    void testRegister(){
        System.out.println("testRegister");
        String newUserUsername = "myaccount";
        String password = "123";
        when(userManagerMock.register(newUserUsername,password)).thenReturn(true);
        boolean result = facade.register(newUserUsername,password);
        assertTrue(result);
        verify(userManagerMock,times(1)).register(newUserUsername,password);
    }

    @Test
    void testGetCurrentPage_BookFound() {
        System.out.println("testGetCurrentPage_BookFound");
        long isbn = 123L;
        UserBook mockUserBook = new UserBook(isbn, 42);
        when(userBookRepositoryMock.findUserBookByID(isbn)).thenReturn(Optional.of(mockUserBook));

        int result = facade.getCurrentPage(isbn);
        assertEquals(1, result);
        verify(userBookRepositoryMock, times(1)).findUserBookByID(isbn);
    }

    @Test
    void testGetCurrentPage_BookNotFound() {
        System.out.println("testGetCurrentPage_BookNotFound");
        long isbn = 123L;

        UserBook mockUserBook = new UserBook(isbn, 2,6,randomDate,randomDate1,false,111,0,0,0,0,0,0);
        when(userBookRepositoryMock.findUserBookByID(isbn)).thenReturn(Optional.empty());
        int result = facade.getCurrentPage(isbn);
        assertEquals(0, result);
        verify(userBookRepositoryMock, times(1)).findUserBookByID(isbn);
    }
    @Test
    void testFindAllUserBooks_ReturnsExpectedList() {
        System.out.println("testFindAllUserBooks_ReturnsExpectedList");
        List<Book> books = List.of(book, book2);
        when(userBookRepositoryMock.findAll()).thenReturn(books);
        List<Book> result = facade.findAllUserBooks();
        assertEquals(2, result.size());
        assertEquals(book.getIsbn(), result.get(0).getIsbn());
        verify(userBookRepositoryMock, times(1)).findAll();
    }

    @Test
    void testFindFinishedBooks_ReturnsExpectedList() {
        System.out.println("testFindFinishedBooks_ReturnsExpectedList");
        List<Book> books = List.of(book, book2);
        when(userBookRepositoryMock.findFinishedBooks()).thenReturn(books);

        List<Book> result = facade.findFinishedBooks();

        assertEquals(2, result.size());
        assertEquals(book.getIsbn(), result.get(0).getIsbn());
        verify(userBookRepositoryMock, times(1)).findFinishedBooks();
    }

    @Test
    void testFindAbandonedBooks_ReturnsExpectedList() {
        System.out.println("testFindAbandonedBooks_ReturnsExpectedList");
        List<Book> books = List.of(book);
        when(userBookRepositoryMock.findAbandonedBooks()).thenReturn(books);

        List<Book> result = facade.findAbandonedBooks();

        assertEquals(1, result.size());
        assertEquals(book.getIsbn(), result.get(0).getIsbn());
        verify(userBookRepositoryMock, times(1)).findAbandonedBooks();
    }

    @Test
    void testFindInProgressBooks_ReturnsExpectedList() {
        System.out.println("testFindInProgressBooks_ReturnsExpectedList");
        List<Book> books = List.of(book, book2);
        when(userBookRepositoryMock.findInProgressBooks()).thenReturn(books);
        List<Book> result = facade.findInProgressBooks();

        assertEquals(2, result.size());
        assertEquals(book.getIsbn(), result.get(0).getIsbn());
        verify(userBookRepositoryMock, times(1)).findInProgressBooks();
    }

    @Test
    void testFindFavoriteBooks_ReturnsExpectedList() {
        System.out.println("testFindFavoriteBooks_ReturnsExpectedList");
        List<Book> books = List.of(book);
        when(userBookRepositoryMock.findFavoriteBooks()).thenReturn(books);

        List<Book> result = facade.findFavoriteBooks();

        assertEquals(1, result.size());
        assertEquals(book.getIsbn(), result.get(0).getIsbn());
        verify(userBookRepositoryMock, times(1)).findFavoriteBooks();
    }

    @Test
    void testSaveUserBook_Success() {
        System.out.println("testSaveUserBook_Success");
        UserBook userBook = new UserBook(123L, 50);
        when(userBookRepositoryMock.save(userBook)).thenReturn(true);

        boolean result = facade.saveUserBook(userBook);

        assertTrue(result);
        verify(userBookRepositoryMock, times(1)).save(userBook);
    }

    @Test
    void testSaveUserBook_Failure() {
        System.out.println("testSaveUserBook_Failure");
        UserBook userBook = new UserBook(123L, 50);
        when(userBookRepositoryMock.save(userBook)).thenReturn(false);

        boolean result = facade.saveUserBook(userBook);

        assertFalse(result);
        verify(userBookRepositoryMock, times(1)).save(userBook);
    }
    @Test
    void testGetStatus_ReturnsCorrectStatus() {
        System.out.println("testGetStatus_ReturnsCorrectStatus");
        long isbn = 123L;
        ReadingStatus expectedStatus = ReadingStatus.IN_PROGRESS;
        when(userBookRepositoryMock.get_status(isbn)).thenReturn(expectedStatus);

        ReadingStatus result = facade.get_status(isbn);

        assertEquals(expectedStatus, result);
        verify(userBookRepositoryMock, times(1)).get_status(isbn);
    }

    @Test
    void testUpdateStatus_Success() {
        System.out.println("testUpdateStatus_Success");
        long isbn = 123L;
        ReadingStatus status = ReadingStatus.FINISHED;
        when(userBookRepositoryMock.updateStatus(status, isbn)).thenReturn(true);

        boolean result = facade.updateStatus(isbn, status);

        assertTrue(result);
        verify(userBookRepositoryMock).updateStatus(status, isbn);
    }

    @Test
    void testUpdateFavorite_Success() {
        System.out.println("testUpdateFavorite_Success");
        long isbn = 456L;
        int isFavorite = 1;
        when(userBookRepositoryMock.updateFavorite(isFavorite, isbn)).thenReturn(true);

        boolean result = facade.updateFavorite(isFavorite, isbn);

        assertTrue(result);
        verify(userBookRepositoryMock).updateFavorite(isFavorite, isbn);
    }

    @Test
    void testUpdateCurrentPage_Success() {
        System.out.println("testUpdateCurrentPage_Success");
        long isbn = 789L;
        int currentPage = 100;
        when(userBookRepositoryMock.updateCurrentPage(isbn, currentPage)).thenReturn(true);

        boolean result = facade.updateCurrentPage(isbn, currentPage);

        assertTrue(result);
        verify(userBookRepositoryMock).updateCurrentPage(isbn, currentPage);
    }

    @Test
    void testUpdateRating_Success() {
        System.out.println("testUpdateRating_Success");
        Rating rating = new Rating(123L, 4, 4,4,4,4,4,
                111);
        when(userBookRepositoryMock.updateRating(rating)).thenReturn(true);

        boolean result = facade.updateRating(rating);

        assertTrue(result);
        verify(userBookRepositoryMock).updateRating(rating);
    }

    @Test
    void testUpdateDateStarted_Success() {
        System.out.println("testUpdateDateStarted_Success");
        long isbn = 321L;
        when(userBookRepositoryMock.update_date_started(isbn, randomDate)).thenReturn(true);

        boolean result = facade.update_date_started(isbn, randomDate);

        assertTrue(result);
        verify(userBookRepositoryMock).update_date_started(isbn, randomDate);
    }
    @Test
    void testUpdateDateFinished_Success() {
        System.out.println("testUpdateDateFinished_Success");
        long isbn = 654L;
        when(userBookRepositoryMock.update_date_finished(isbn, randomDate)).thenReturn(true);

        boolean result = facade.update_date_finished(isbn, randomDate);

        assertTrue(result);
        verify(userBookRepositoryMock).update_date_finished(isbn, randomDate);
    }

    @Test
    void testDeleteBookFromUserLibrary_Failure() {
        System.out.println("testDeleteBookFromUserLibrary_Failure");
        long isbn = 123L;
        when(userBookRepositoryMock.delete(isbn)).thenReturn(false);

        boolean result = facade.delete_book_from_user_library(isbn);

        assertFalse(result);
        verify(userBookRepositoryMock).delete(isbn);
    }



    @Test
    void testDeleteBookFromUserLibrary_Success() {
        System.out.println("testDeleteBookFromUserLibrary_Success");
        long isbn = 123L;
        when(userBookRepositoryMock.delete(isbn)).thenReturn(true);

        boolean result = facade.delete_book_from_user_library(isbn);

        assertTrue(result);
        verify(userBookRepositoryMock).delete(isbn);
    }

    @Test
    void testSaveBook_Success() {
        System.out.println("testSaveBook_Success");
        Book book = new Book(123L, "Author", "Title", "Summary", "image.jpg", 300, "Publisher", randomDate, randomDate1);
        when(bookRepositoryMock.save(book)).thenReturn(true);

        boolean result = facade.saveBook(book);

        assertTrue(result);
        verify(bookRepositoryMock).save(book);
    }
    @Test
    void testSaveBook_Failure() {
        System.out.println("testSaveBook_Failure");
        Book book = new Book(123L, "Author", "Title", "Summary", "image.jpg", 300, "Publisher",randomDate, randomDate1);
        when(bookRepositoryMock.save(book)).thenReturn(false);

        boolean result = facade.saveBook(book);

        assertFalse(result);
        verify(bookRepositoryMock).save(book);
    }

    @Test
    void testFindAllBooks() {
        System.out.println("testFindAllBooks");
        List<Book> books = List.of(book,book2);
        when(bookRepositoryMock.findAll()).thenReturn(books);

        List<Book> result = facade.findAllBooks();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(bookRepositoryMock).findAll();
    }

    @Test
    void testFindBookById_Success() {
        System.out.println("testFindBookById_Success");
        when(bookRepositoryMock.findByID(book.isbn())).thenReturn(Optional.of(book));

        Optional<Book> result = facade.findBookById(book.isbn());

        assertTrue(result.isPresent());
        assertEquals(book, result.get());
        verify(bookRepositoryMock).findByID(book.isbn());
    }

    @Test
    void testFindBookById_Failure() {
        System.out.println("testFindBookById_Failure");
        long isbn = 123L;
        when(bookRepositoryMock.findByID(isbn)).thenReturn(Optional.empty());

        Optional<Book> result = facade.findBookById(isbn);

        assertFalse(result.isPresent());
        verify(bookRepositoryMock).findByID(isbn);
    }

    @Test
    void testFindBookByAuthor_Success() {
        System.out.println("testFindBookByAuthor_Success");
        String author = "Victor Hugo";
        when(bookRepositoryMock.findByAuthor(author)).thenReturn(List.of(book));

        List<Book> result = facade.findBookByAuthor(author);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookRepositoryMock).findByAuthor(author);
    }
    @Test
    void testFindBookByAuthor_Empty() {
        System.out.println("testFindBookByAuthor_Empty");
        String author = "Unknown Author";
        when(bookRepositoryMock.findByAuthor(author)).thenReturn(Collections.emptyList());

        List<Book> result = facade.findBookByAuthor(author);

        assertTrue(result.isEmpty());
        verify(bookRepositoryMock).findByAuthor(author);
    }


    @Test
    void testFindAllCommentByISBN_Success() {
        System.out.println("testFindAllCommentByISBN_Success");
        long isbn = 123L;
        List<Comment> expectedComments = List.of(
                new Comment(1, "Super livre", randomDate, isbn, 101),
                new Comment(2, "Pas mal", randomDate, isbn, 102)
        );

        when(commentRepositoryMock.findAllbyISBN(isbn)).thenReturn(expectedComments);
        List<Comment> result = facade.findAllCommentByISBN(isbn);
        assertEquals(expectedComments, result);
        verify(commentRepositoryMock).findAllbyISBN(isbn);
    }

    @Test
    void testSaveComment_Success() {
        System.out.println("testSaveComment_Success");
        Comment comment = new Comment(1, "Très intéressant",randomDate, 123L, 111);

        when(commentRepositoryMock.save(comment)).thenReturn(true);

        boolean result = facade.saveComment(comment);

        assertTrue(result);
        verify(commentRepositoryMock).save(comment);
    }

    @Test
    void testGetStartedBookDate_Success() {
        System.out.println("testGetStartedBookDate_Success");
        long isbn = 123L;
        UserBook userBook = mock(UserBook.class);
        when(userBook.getDate_started()).thenReturn(randomDate);
        when(userBookRepositoryMock.findUserBookByID(isbn)).thenReturn(Optional.of(userBook));

        LocalDate result = facade.getStartedBookDate(isbn);

        assertEquals(randomDate, result);
        verify(userBookRepositoryMock).findUserBookByID(isbn);
    }

    @Test
    void testGetEndedBookDate_Success() {
        System.out.println("testGetEndedBookDate_Success");
        long isbn = 123L;
        UserBook userBook = mock(UserBook.class);
        when(userBook.getDate_finished()).thenReturn(randomDate);
        when(userBookRepositoryMock.findUserBookByID(isbn)).thenReturn(Optional.of(userBook));

        LocalDate result = facade.getEndedBookDate(isbn);

        assertEquals(randomDate, result);
        verify(userBookRepositoryMock).findUserBookByID(isbn);
    }


}