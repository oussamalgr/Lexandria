package be.esi.lexandria.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class RatingTest {

    @Test
    @DisplayName("Rating constructor and getters should work correctly")
    void testRatingConstruction() {
        // Arrange
        long bookIsbn = 9781234567897L;
        int romanceRating = 5;
        int thrillerRating = 4;
        int fantasyRating = 3;
        int funRating = 5;
        int educationalRating = 2;
        int originalityRating = 4;
        int idUser = 123;

        // Act
        Rating rating = new Rating(bookIsbn, romanceRating, thrillerRating, fantasyRating,
                funRating, educationalRating, originalityRating, idUser);

        // Assert
        assertEquals(bookIsbn, rating.getBook_isbn());
        assertEquals(romanceRating, rating.getRomance_rating());
        assertEquals(thrillerRating, rating.getThriller_rating());
        assertEquals(fantasyRating, rating.getFantasy_rating());
        assertEquals(funRating, rating.getFun_rating());
        assertEquals(educationalRating, rating.getEducational_rating());
        assertEquals(originalityRating, rating.getOriginal_rating());
        assertEquals(idUser, rating.getIdUser());
    }

    @ParameterizedTest
    @DisplayName("Rating should accept different valid rating values")
    @ValueSource(ints = {0, 1, 5, 10})
    void testRatingWithValidValues(int ratingValue) {
        // Act
        Rating rating = new Rating(9781234567897L, ratingValue, ratingValue,
                ratingValue, ratingValue, ratingValue, ratingValue, 123);

        // Assert
        assertEquals(ratingValue, rating.getRomance_rating());
        assertEquals(ratingValue, rating.getThriller_rating());
        assertEquals(ratingValue, rating.getFantasy_rating());
        assertEquals(ratingValue, rating.getFun_rating());
        assertEquals(ratingValue, rating.getEducational_rating());
        assertEquals(ratingValue, rating.getOriginal_rating());
    }

    // Note : in the database, it wouldn't be valid because of the check constraint but it's possible in java
    @Test
    @DisplayName("Rating should handle boundary values")
    void testRatingWithBoundaryValues() {
        // Act
        Rating rating = new Rating(9781234567897L, 0, Integer.MAX_VALUE,
                Integer.MIN_VALUE, -1, 11, 100, 123);

        // Assert - The class doesn't validate inputs, so this tests that it at least accepts them
        assertEquals(0, rating.getRomance_rating());
        assertEquals(Integer.MAX_VALUE, rating.getThriller_rating());
        assertEquals(Integer.MIN_VALUE, rating.getFantasy_rating());
        assertEquals(-1, rating.getFun_rating());
        assertEquals(11, rating.getEducational_rating());
        assertEquals(100, rating.getOriginal_rating());
    }
}