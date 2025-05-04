package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.login.UserManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

class RatingRepositoryTest {
    private RatingDAO ratingDAO;
    private RatingRepository ratingRepository;
    private Rating rating;
    private static final int CURRENT_USER = 111;

    @BeforeEach
    void setUp(){

        rating = new Rating(123456L, 5, 5, 5, 5, 5, 5, CURRENT_USER);

        ratingDAO = mock(RatingDAO.class);
        when(ratingDAO.findAll()).thenReturn(List.of(rating));
        ratingRepository = new RatingRepository(ratingDAO);
    }

    @Test
    void testSave(){
        System.out.println("testSave");
        Rating rating1 = new Rating(1111L, 1, 1, 1, 1, 1, 1, CURRENT_USER);
        when(ratingDAO.save(rating1)).thenReturn(rating1.getBook_isbn());
        boolean result = ratingRepository.save(rating1);
        assertTrue(result);
        verify(ratingDAO,times(1)).save(rating1);
    }

    @Test
    void testFindByIdSuccess(){
        System.out.println("testFindByIdSuccess");
        List<Rating> ratingsList = ratingRepository.findById(rating.getBook_isbn());
        assertFalse(ratingsList.isEmpty());
    }
    @Test
    void testFindByIdFailed(){
        System.out.println("testFindByIdFailed");
        // Does not exist in the table
        long wrongISBN = 123321L;
        List<Rating> ratingsList = ratingRepository.findById(wrongISBN);
        assertTrue(ratingsList.isEmpty());
    }

    @Test
    void testDeleteSuccess(){
        System.out.println("testDeleteSuccess");
        when(ratingDAO.delete(rating.getBook_isbn())).thenReturn(true);
        boolean result = ratingRepository.delete(rating.getBook_isbn());
        assertTrue(result);
        verify(ratingDAO,times(1)).delete(rating.getBook_isbn());

    }





}