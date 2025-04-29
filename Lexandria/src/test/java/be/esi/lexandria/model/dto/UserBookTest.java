package be.esi.lexandria.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class UserBookTest {

    @Test
    @DisplayName("UserBook full constructor and getters should work correctly")
    void testUserBookFullConstruction() {
        // Arrange
        long isbn = 9781234567897L;
        int statusId = 2;
        int currentPage = 100;
        LocalDate dateStarted = LocalDate.of(2023, 1, 1);
        LocalDate dateFinished = LocalDate.of(2023, 1, 15);
        boolean favorite = true;
        int numUser = 123;
        int romanceRating = 5;
        int fantasyRating = 4;
        int thrillerRating = 3;
        int funRating = 5;
        int educationalRating = 2;
        int originalityRating = 4;

        // Act
        UserBook userBook = new UserBook(isbn, statusId, currentPage, dateStarted, dateFinished,
                favorite, numUser, romanceRating, fantasyRating, thrillerRating,
                funRating, educationalRating, originalityRating);

        // Assert
        assertEquals(isbn, userBook.getIsbn());
        assertEquals(currentPage, userBook.getCurrent_page());
        assertEquals(dateStarted, userBook.getDate_started());
        assertEquals(dateFinished, userBook.getDate_finished());
        assertTrue(userBook.isFavorite());
        assertEquals(numUser, userBook.getNum_user());
    }

    @Test
    @DisplayName("UserBook simplified constructor should initialize with default values")
    void testUserBookSimplifiedConstruction() {
        // Arrange
        long isbn = 9781234567897L;
        int numUser = 123;

        // Act
        UserBook userBook = new UserBook(isbn, numUser);

        // Assert
        assertEquals(isbn, userBook.getIsbn());
        assertEquals(numUser, userBook.getNum_user());

        // Check default values
        assertEquals(1, userBook.getCurrent_page());
        assertNull(userBook.getDate_started());
        assertNull(userBook.getDate_finished());
        assertFalse(userBook.isFavorite());
    }

    @Test
    @DisplayName("UserBook equals and hashCode should work correctly")
    void testUserBookEqualsAndHashCode() {
        // Arrange
        LocalDate dateStarted = LocalDate.of(2023, 1, 1);
        LocalDate dateFinished = LocalDate.of(2023, 1, 15);

        UserBook userBook1 = new UserBook(9781234567897L, 2, 100, dateStarted, dateFinished,
                true, 123, 5, 4, 3, 5, 2, 4);

        UserBook userBook2 = new UserBook(9781234567897L, 2, 100, dateStarted, dateFinished,
                true, 123, 5, 4, 3, 5, 2, 4);

        UserBook differentUserBook = new UserBook(1234567890123L, 1, 50, dateStarted, dateFinished,
                false, 456, 3, 2, 4, 3, 1, 5);

        // Assert
        assertEquals(userBook1, userBook2, "UserBooks with identical attributes should be equal");
        assertNotEquals(userBook1, differentUserBook, "UserBooks with different attributes should not be equal");
        assertEquals(userBook1.hashCode(), userBook2.hashCode(), "Equal UserBooks should have the same hash code");
    }

    @Test
    @DisplayName("UserBook toString should include all fields")
    void testUserBookToString() {
        // Arrange
        LocalDate dateStarted = LocalDate.of(2023, 1, 1);
        LocalDate dateFinished = LocalDate.of(2023, 1, 15);

        UserBook userBook = new UserBook(9781234567897L, 2, 100, dateStarted, dateFinished,
                true, 123, 5, 4, 3, 5, 2, 4);

        // Act
        String userBookString = userBook.toString();

        // Assert
        assertTrue(userBookString.contains("9781234567897"), "toString should contain ISBN");
        assertTrue(userBookString.contains("2"), "toString should contain status_id");
        assertTrue(userBookString.contains("100"), "toString should contain current_page");
        assertTrue(userBookString.contains(dateStarted.toString()), "toString should contain date_started");
        assertTrue(userBookString.contains(dateFinished.toString()), "toString should contain date_finished");
        assertTrue(userBookString.contains("true"), "toString should contain favorite");
        assertTrue(userBookString.contains("123"), "toString should contain num_user");
        assertTrue(userBookString.contains("romance_rating=5"), "toString should contain romance_rating");
    }

    @Test
    @DisplayName("UserBook should handle null dates properly")
    void testUserBookWithNullDates() {
        // Arrange & Act
        UserBook userBook = new UserBook(9781234567897L, 2, 100, null, null,
                true, 123, 5, 4, 3, 5, 2, 4);

        // Assert
        assertNull(userBook.getDate_started());
        assertNull(userBook.getDate_finished());
    }
}