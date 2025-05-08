package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.dto.UserBook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserBookRepositoryTest {

    private UserBookDao userBookDao;
    private UserBookRepository userBookRepository;
    private Book book;
    private UserBook userBook;
    private static int CURRENT_USER = 111;

    @BeforeEach
    void setUp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate publishDate = LocalDate.parse("2021-05-29", formatter);
        LocalDate addedDate = LocalDate.parse("2025-04-29", formatter);
        book = new Book(569887456L, "Kishimoto", "Naruto", "Lhistoire dun orphelin",
                "naruto.png", 120, "Kana", publishDate, addedDate);

        userBook = new UserBook(book.isbn(), 2, 1, null, null, false,
                CURRENT_USER, 0, 0, 0, 0, 0, 0);
        userBookDao = mock(UserBookDao.class);
        loadList();
        userBookRepository = new UserBookRepository(userBookDao);
    }


    private void loadList() {
        when(userBookDao.findAll(CURRENT_USER)).thenReturn(List.of(book));
        when(userBookDao.findToReadBooks(CURRENT_USER)).thenReturn(List.of(book));
        when(userBookDao.findFavoriteBooks(CURRENT_USER)).thenReturn(List.of());
        when(userBookDao.findAbandonedBooks(CURRENT_USER)).thenReturn(List.of());
        when(userBookDao.findFinishedBooks(CURRENT_USER)).thenReturn(List.of());
        when(userBookDao.findInProgressBooks(CURRENT_USER)).thenReturn(List.of());


    }

    @Test
    void testFindByIdSuccess() {
        System.out.println("testFindByIdSuccess");
        when(userBookDao.findByID(book.isbn(), CURRENT_USER)).thenReturn(Optional.of(book));
        Optional<Book> result = userBookRepository.findByID(book.isbn());
        assertTrue(result.isPresent());
        assertEquals(book, result.get());
        verify(userBookDao, times((0))).findByID(book.isbn(), CURRENT_USER);
    }


    @Test
    void testFindByIdDoesNotExist() {
        System.out.println("testFindByIdDoesNotExist");
        when(userBookDao.findByID(123456L, CURRENT_USER)).thenReturn(Optional.empty());
        Optional<Book> result = userBookRepository.findByID(123456L);
        assertFalse(result.isPresent());
        verify(userBookDao, times(1)).findByID(123456L, CURRENT_USER);
    }

    @Test
    void testSaveUserBookSuccess() {
        System.out.println("testSaveUserBookSuccess");
        UserBook userBook = new UserBook(123789L, CURRENT_USER);
        when(userBookDao.save(userBook)).thenReturn(true);
        boolean result = userBookRepository.save(userBook);
        assertTrue(result);
        verify(userBookDao, times(1)).save(userBook);
    }

    @Test
    void testSaveUserBookFailed() {
        System.out.println("testSaveUserBookFailed");
        when(userBookDao.save(userBook)).thenReturn(false);
        boolean result = userBookRepository.save(userBook);
        assertFalse(result);
        verify(userBookDao, times(1)).save(userBook);
    }

    @Test
    void testFindUserBookByIDSuccess() {
        System.out.println("testFindUserBookByID");
        when(userBookDao.findUserBookByID(book.isbn(), CURRENT_USER)).thenReturn(Optional.of(userBook));
        Optional<UserBook> result = userBookRepository.findUserBookByID(userBook.getIsbn());
        assertTrue(result.isPresent());
        assertEquals(userBook, result.get());
        verify(userBookDao, times((1))).findUserBookByID(userBook.getIsbn(), CURRENT_USER);
    }

    @Test
    void testUpdateStatusSuccess() {
        System.out.println("testUpdateStatusSuccess");
        ReadingStatus progress = ReadingStatus.IN_PROGRESS;
        when(userBookDao.getStatus(book.isbn(), CURRENT_USER)).thenReturn(ReadingStatus.IN_PROGRESS);
        when(userBookDao.updateStatus(progress, book.isbn(), CURRENT_USER)).thenReturn(true);
        boolean result = userBookRepository.updateStatus(progress, book.isbn());
        assertTrue(result);
        verify(userBookDao, times((1))).updateStatus(progress, book.isbn(), CURRENT_USER);

    }

    @Test
    void testUpdateStatusFailed() {
        System.out.println("testUpdateStatusSuccess");
        ReadingStatus progress = ReadingStatus.IN_PROGRESS;
        long ISBN = 1111L;
        when(userBookDao.getStatus(ISBN, CURRENT_USER)).thenReturn(ReadingStatus.IN_PROGRESS);
        when(userBookDao.updateStatus(progress, ISBN, CURRENT_USER)).thenReturn(false);
        boolean result = userBookRepository.updateStatus(progress, ISBN);
        assertFalse(result);
        verify(userBookDao, times((1))).updateStatus(progress, ISBN, CURRENT_USER);
    }


    @Test
    void testUpdateFavoriteSuccess() {
        System.out.println("testUpdateFavoriteSuccess");
        when(userBookDao.updateFavorite(1, book.isbn(), CURRENT_USER)).thenReturn(true);
        boolean result = userBookRepository.updateFavorite(1, book.isbn());
        assertTrue(result);
        verify(userBookDao, times(1)).updateFavorite(1, book.isbn(), CURRENT_USER);

    }

    @Test
    void testUpdateFavoriteFailed() {
        System.out.println("testUpdateFavoriteFailed");
        long isbn = 1111L;
        when(userBookDao.updateFavorite(1, isbn, CURRENT_USER)).thenReturn(true);
        boolean result = userBookRepository.updateFavorite(1, isbn);
        assertTrue(result);
        verify(userBookDao, times(1)).updateFavorite(1, isbn, CURRENT_USER);

    }

    @Test
    void testUpdateCurrentPageSuccess() {
        System.out.println("testUpdateCurrentPageSuccess");
        int current_page = 5;
        when(userBookDao.updateCurrentPage(book.isbn(), CURRENT_USER, current_page)).thenReturn(true);
        boolean result = userBookRepository.updateCurrentPage(book.isbn(), current_page);
        assertTrue(result);
        verify(userBookDao, times(1)).updateCurrentPage(book.isbn(), CURRENT_USER, current_page);
    }

    @Test
    void testUpdateCurrentPageFailed() {
        System.out.println("testUpdateCurrentPageFailed");
        int current_page = 5;
        long isbn = 1234L;
        when(userBookDao.updateCurrentPage(isbn, CURRENT_USER, current_page)).thenReturn(false);
        boolean result = userBookRepository.updateCurrentPage(isbn, current_page);
        assertFalse(result);
        verify(userBookDao, times(1)).updateCurrentPage(isbn, CURRENT_USER, current_page);

    }

    @Test
    void testUpdateRatingSuccess() {
        System.out.println("testUpdateRatingSuccess");
        Rating rating = new Rating(book.isbn(), 5, 5, 5, 5, 5, 5, CURRENT_USER);
        when(userBookDao.updateRating(rating)).thenReturn(true);
        boolean result = userBookRepository.updateRating(rating);
        assertTrue(result);
        verify(userBookDao, times(1)).updateRating(rating);

    }

    @Test
    void testUpdateRatingFailed() {
        System.out.println("testUpdateRatingFailed");
        long isbn = 111111L;
        Rating rating = new Rating(isbn, 5, 5, 5, 5, 5, 5, CURRENT_USER);
        when(userBookDao.updateRating(rating)).thenReturn(false);
        boolean result = userBookRepository.updateRating(rating);
        assertFalse(result);
        verify(userBookDao, times(1)).updateRating(rating);
    }

    @Test
    void testFindAll() {
        System.out.println("testFindAll");
        when(userBookDao.findAll(CURRENT_USER)).thenReturn(List.of(book));
        List<Book> books = userBookRepository.findAll();
        assertEquals(1, books.size());
        verify(userBookDao, times(1)).findAll(CURRENT_USER);

    }

    @Test
    void testFindByAuthor() {
        System.out.println("testFindByAuthor");
        List<Book> books = userBookRepository.findByAuthor(book.author());
        assertEquals(1, books.size());
    }

    @Test
    void testFindToReadBooks() {
        System.out.println("testFindToReadBooks");
        List<Book> books = userBookRepository.findToReadBooks();

        assertEquals(1, books.size());
    }

    @Test
    void testFindFinishedBooks() {
        System.out.println("testFindFinishedBooks");
        List<Book> books = userBookRepository.findFinishedBooks();
        assertEquals(0, books.size());
    }

    @Test
    void testAbandonnedBooks() {
        System.out.println("testAbandonnedBooks");
        List<Book> books = userBookRepository.findAbandonedBooks();
        assertEquals(0, books.size());
    }

    @Test
    void testFindInProgressBooks() {
        System.out.println("testFindInProgressBooks");
        List<Book> books = userBookRepository.findInProgressBooks();
        assertEquals(0, books.size());
    }

    @Test
    void testFindFavoriteBooks(){
        System.out.println("testFindFavoriteBooks");
        List<Book> books = userBookRepository.findFavoriteBooks();
        assertEquals(0,books.size());
    }

    @Test
    void testUpdateDateFinished(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        System.out.println("testUpdateDateFinished");
        LocalDate date = LocalDate.parse("2025-10-12",formatter);
        when(userBookDao.update_date_finished(book.isbn(),CURRENT_USER,date)).thenReturn(true);
        boolean result = userBookRepository.update_date_finished(book.isbn(),date);
        assertTrue(result);
        verify(userBookDao,times(1)).update_date_finished(book.isbn(),CURRENT_USER,date);
    }
    @Test
    void testUpdateDateStarted(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        System.out.println("testUpdateDateStarted");
        LocalDate date = LocalDate.parse("2025-10-12",formatter);
        when(userBookDao.update_date_started(book.isbn(),CURRENT_USER,date)).thenReturn(true);
        boolean result = userBookRepository.update_date_started(book.isbn(),date);
        assertTrue(result);
        verify(userBookDao,times(1)).update_date_started(book.isbn(),CURRENT_USER,date);
    }
    @Test
    void testDeleteSuccess(){
        System.out.println("testDeleteSuccess");
        when(userBookDao.delete(book.isbn(),CURRENT_USER)).thenReturn(true);
        boolean result = userBookRepository.delete(book.isbn());
        assertTrue(result);
        verify(userBookDao,times(1)).delete(book.isbn(),CURRENT_USER);
    }

    @Test
    void testGetStatus(){
        System.out.println("testGetStatus");
        when(userBookDao.getStatus(book.isbn(),CURRENT_USER)).thenReturn(ReadingStatus.IN_PROGRESS);
        ReadingStatus readingStatus = userBookRepository.get_status(book.isbn());
        assertEquals(ReadingStatus.IN_PROGRESS,readingStatus);
        verify(userBookDao,times(1)).getStatus(book.isbn(),CURRENT_USER);
    }
}