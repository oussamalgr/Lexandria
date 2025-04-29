package be.esi.lexandria.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class ReadingStatisticsTest {

    @Test
    @DisplayName("ReadingStatistics record construction and getter methods should work correctly")
    void testReadingStatisticsConstruction() {
        // Arrange
        int totalBooks = 100;
        int booksInProgress = 25;
        int booksFinished = 50;
        int favoriteBooks = 30;
        int booksAbandoned = 5;

        // Act
        ReadingStatistics stats = new ReadingStatistics(totalBooks, booksInProgress,
                booksFinished, favoriteBooks, booksAbandoned);

        // Assert
        assertEquals(totalBooks, stats.totalBooks());
        assertEquals(totalBooks, stats.getTotalBooks());
        assertEquals(booksInProgress, stats.booksInProgress());
        assertEquals(booksInProgress, stats.getBooksInProgress());
        assertEquals(booksFinished, stats.booksFinished());
        assertEquals(booksFinished, stats.getBooksFinished());
        assertEquals(favoriteBooks, stats.favoriteBooks());
        assertEquals(favoriteBooks, stats.getFavoriteBooks());
        assertEquals(booksAbandoned, stats.booksAbandoned());
        assertEquals(booksAbandoned, stats.getBooksAbandoned());
    }

    @Test
    @DisplayName("ReadingStatistics records with same values should be equal")
    void testReadingStatisticsEquality() {
        // Arrange
        ReadingStatistics stats1 = new ReadingStatistics(100, 25, 50, 30, 5);
        ReadingStatistics stats2 = new ReadingStatistics(100, 25, 50, 30, 5);
        ReadingStatistics differentStats = new ReadingStatistics(200, 40, 100, 60, 10);

        // Assert
        assertEquals(stats1, stats2, "Stats with identical values should be equal");
        assertNotEquals(stats1, differentStats, "Stats with different values should not be equal");
        assertEquals(stats1.hashCode(), stats2.hashCode(), "Equal stats should have the same hash code");
    }

    @Test
    @DisplayName("ReadingStatistics toString method should contain all statistics")
    void testReadingStatisticsToString() {
        // Arrange
        ReadingStatistics stats = new ReadingStatistics(100, 25, 50, 30, 5);

        // Act
        String statsString = stats.toString();

        // Assert
        assertTrue(statsString.contains("100"), "toString should contain totalBooks");
        assertTrue(statsString.contains("25"), "toString should contain booksInProgress");
        assertTrue(statsString.contains("50"), "toString should contain booksFinished");
        assertTrue(statsString.contains("30"), "toString should contain favoriteBooks");
        assertTrue(statsString.contains("5"), "toString should contain booksAbandoned");
    }

    @ParameterizedTest
    @DisplayName("ReadingStatistics should handle zero and boundary values")
    @CsvSource({
            "0, 0, 0, 0, 0",                                                 // Zero values case
            "2147483647, 2147483647, 2147483647, 2147483647, 2147483647",   // Boundary case (Integer.MAX_VALUE)
            "-10, -5, -5, -3, -2"                                            // Negative values (not valid in real-world scenarios)
    })
    void testReadingStatisticsWithSpecialValues(int totalBooks, int booksInProgress,
                                                int booksFinished, int favoriteBooks,
                                                int booksAbandoned) {
        // Act
        ReadingStatistics stats = new ReadingStatistics(totalBooks, booksInProgress,
                booksFinished, favoriteBooks, booksAbandoned);

        // Assert
        assertEquals(totalBooks, stats.getTotalBooks());
        assertEquals(booksInProgress, stats.getBooksInProgress());
        assertEquals(booksFinished, stats.getBooksFinished());
        assertEquals(favoriteBooks, stats.getFavoriteBooks());
        assertEquals(booksAbandoned, stats.getBooksAbandoned());
    }
}