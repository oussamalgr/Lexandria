package be.esi.lexandria.model.scanner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScanResultTest {

    @Test
    @DisplayName("Constructor for success should initialize fields correctly")
    void constructor_success_shouldInitializeFieldsCorrectly() {
        // Arrange
        String isbn = "9781234567897";
        String title = "Test Book";
        String author = "Test Author";
        int year = 2022;
        String coverUrl = "http://example.com/cover.jpg";
        int pages = 200;

        // Act
        ScanResult result = new ScanResult(isbn, title, author, year, coverUrl, pages);

        // Assert
        assertTrue(result.isSuccess());
        assertEquals(isbn, result.getIsbn());
        assertEquals(title, result.getTitle());
        assertEquals(author, result.getAuthor());
        assertEquals(year, result.getYear());
        assertEquals(coverUrl, result.getCoverUrl());
        assertEquals(pages, result.getPages());
        assertNull(result.getErrorMessage());
    }

    @Test
    @DisplayName("Constructor for failure should initialize fields correctly")
    void constructor_failure_shouldInitializeFieldsCorrectly() {
        // Arrange
        String errorMessage = "Error message";

        // Act
        ScanResult result = new ScanResult(errorMessage);

        // Assert
        assertFalse(result.isSuccess());
        assertEquals(errorMessage, result.getErrorMessage());
        assertNull(result.getIsbn());
        assertNull(result.getTitle());
        assertNull(result.getAuthor());
        assertEquals(0, result.getYear());
        assertNull(result.getCoverUrl());
        assertEquals(0, result.getPages());
    }

    @Test
    @DisplayName("Success getter should return true for successful scan")
    void isSuccess_shouldReturnTrue_forSuccessfulScan() {
        // Arrange
        ScanResult result = new ScanResult("9781234567897", "Title", "Author", 2023, "url", 100);

        // Act & Assert
        assertTrue(result.isSuccess());
        assertEquals(result.getIsbn(), "9781234567897");
        assertEquals(result.getTitle(), "Title");
        assertEquals(result.getAuthor(), "Author");
        assertEquals(result.getYear(), 2023);
        assertEquals(result.getCoverUrl(), "url");
        assertEquals(result.getPages(), 100);
    }

    @Test
    @DisplayName("Success getter should return false for failed scan")
    void isSuccess_shouldReturnFalse_forFailedScan() {
        // Arrange
        ScanResult result = new ScanResult("Error occurred");

        // Act & Assert
        assertFalse(result.isSuccess());
    }
}