package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookRepositoryTest {

    private BookDao bookDao;
    private BookRepository bookRepository;
    private Book  book;


    @BeforeEach
    void setUp(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate publishDate = LocalDate.parse("2021-05-29",formatter);
        LocalDate addedDate = LocalDate.parse("2025-04-29",formatter);
        book = new Book(569887456L,"Kishimoto","Naruto","Lhistoire dun orphelin",
                "naruto.png",120,"Kana",publishDate,addedDate);

        bookDao = mock(BookDao.class);
        when(bookDao.findAll()).thenReturn(List.of(book));
        bookRepository = new BookRepository(bookDao);
    }

    @Test
    void testFindByIdSuccess(){
        System.out.println("testFindByIdSuccess");
        when(bookDao.findByID(book.isbn())).thenReturn(Optional.of(book));
        Optional<Book> result = bookRepository.findByID(569887456L);
        assertTrue(result.isPresent());
        assertEquals(book,result.get());
        verify(bookDao,times(0)).findByID(book.isbn());
    }

    @Test
    void testFindByIdDoesNotExist() {
        System.out.println("testFindByIdDoesNotExist");
        when(bookDao.findByID(2456456L)).thenReturn(Optional.empty());
        Optional<Book> result = bookRepository.findByID(2456456L);
        assertFalse(result.isPresent());
        verify(bookDao, times(1)).findByID(2456456L);
    }

    @Test
    void testFindByAuthorSuccess(){
        System.out.println("testFindByAuthorSuccess");
        List<Book> result = bookRepository.findByAuthor("Kishimoto");
        assertFalse(result.isEmpty());
    }

    @Test
    void testFindByAuthorNonExistent(){
        System.out.println("testFindByAuthorNonExistent");
        List<Book> result = bookRepository.findByAuthor("akira");
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindByTitleSuccess(){
        System.out.println("testFindByTitleSuccess");
        List<Book> result = bookRepository.findByTitle("Naruto");
        assertFalse(result.isEmpty());
    }

    @Test
    void testFindByTitleNonExistent(){
        System.out.println("testFindByTitleNonExistent");
        List<Book> result = bookRepository.findByTitle("DragonBall");
        assertTrue(result.isEmpty());
    }

    @Test
    void testDeleteBookSuccess(){
        System.out.println("testDeleteBookSuccess");
        when(bookDao.delete(book.isbn())).thenReturn(true);
        boolean result = bookRepository.delete(book.isbn());
        assertTrue(result);
        verify(bookDao,times(1)).delete(book.isbn());

    }
    @Test
    void testDeleteBookFailed(){
        System.out.println("testDeleteBookFailed");
        when(bookDao.delete(123123L)).thenReturn(false);
        boolean result = bookRepository.delete(123123L);
        assertFalse(result);
        verify(bookDao,times(1)).delete(123123L);

    }

    @Test
    void findByAuthorAndTitleSuccess(){
        System.out.println("findByAuhorAndTitleSuccess");
        List<Book>  authorTitleBooks = bookRepository.findByAuthorAndTitle("Kishimoto","Naruto");
        assertFalse(authorTitleBooks.isEmpty());
    }

    @Test
    void findByAuthorAndTitleNonExistent(){
        System.out.println("findByAuhorAndTitleNonExistent");
        List<Book>  authorTitleBooks = bookRepository.findByAuthorAndTitle("akira","Naruto");
        assertTrue(authorTitleBooks.isEmpty());
    }

    @Test
    void testFindAll(){
        System.out.println("testFindAll");
        when(bookDao.findAll()).thenReturn(List.of(book));
        List<Book> bookList = bookRepository.findAll();
        assertFalse(bookList.isEmpty());
        //une fois û au setup
        verify(bookDao,times(1)).findAll();
    }

    @Test
    void testSaveSuccess(){
        System.out.println("testSaveSuccess");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate publishDate = LocalDate.parse("2021-05-29",formatter);
        LocalDate addedDate = LocalDate.parse("2025-04-29",formatter);
        Book newBook = new Book(1698234564L,"Kishimoto","dragon ball","Lhistoire dun héro",
                "dragon.png",150,"kyoto",publishDate,addedDate);
        when(bookDao.save(newBook)).thenReturn(true);
        boolean result = bookRepository.save(newBook);
        assertTrue(result);
        verify(bookDao,times(1)).save(newBook);
    }
    @Test
    void testSaveFailed(){
        System.out.println("testSaveFailed");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate publishDate = LocalDate.parse("2021-05-29",formatter);
        LocalDate addedDate = LocalDate.parse("2025-04-29",formatter);
        // Same isbn as book
        Book newBook = new Book(569887456L,"Kishimoto","dragon ball","Lhistoire dun héro",
                "dragon.png",150,"kyoto",publishDate,addedDate);
        when(bookDao.save(newBook)).thenReturn(false);
        boolean result = bookRepository.save(newBook);
        assertFalse(result);
        verify(bookDao,times(1)).save(newBook);
    }



}