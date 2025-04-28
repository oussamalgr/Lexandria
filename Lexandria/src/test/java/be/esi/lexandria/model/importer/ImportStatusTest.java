package be.esi.lexandria.model.importer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ImportStatusTest {

    @Test
    @DisplayName("Constructor for progress update should initialize fields correctly")
    void constructor_progressUpdate_shouldInitializeFields() {
        // Arrange
        int totalBooks = 100;
        int importedBooks = 30;
        int duplicateBooks = 5;
        int errorCount = 2;

        // Act
        ImportStatus status = new ImportStatus(totalBooks, importedBooks, duplicateBooks, errorCount);

        // Assert
        assertEquals(totalBooks, status.getTotalBooks());
        assertEquals(importedBooks, status.getImportedBooks());
        assertEquals(duplicateBooks, status.getDuplicateBooks());
        assertEquals(errorCount, status.getErrorCount());
        assertFalse(status.isCompleted());
        assertNull(status.getMessage());
    }

    @Test
    @DisplayName("Constructor for final result should initialize fields correctly")
    void constructor_finalResult_shouldInitializeFields() {
        // Arrange
        int totalBooks = 100;
        int importedBooks = 75;
        int duplicateBooks = 20;
        int errorCount = 5;
        String message = "Import completed with some errors";
        boolean isCompleted = true;

        // Act
        ImportStatus status = new ImportStatus(totalBooks, importedBooks, duplicateBooks,
                errorCount, message, isCompleted);

        // Assert
        assertEquals(totalBooks, status.getTotalBooks());
        assertEquals(importedBooks, status.getImportedBooks());
        assertEquals(duplicateBooks, status.getDuplicateBooks());
        assertEquals(errorCount, status.getErrorCount());
        assertEquals(message, status.getMessage());
        assertTrue(status.isCompleted());
    }

    @Test
    @DisplayName("asCompleted should create a new completed status with the same statistics")
    void asCompleted_shouldCreateCompletedStatus() {
        // Arrange
        ImportStatus inProgress = new ImportStatus(100, 50, 10, 5);
        String completionMessage = "Import finished successfully";

        assertFalse(inProgress.isCompleted());

        // Act
        ImportStatus completed = inProgress.asCompleted(completionMessage);

        // Assert
        assertEquals(inProgress.getTotalBooks(), completed.getTotalBooks());
        assertEquals(inProgress.getImportedBooks(), completed.getImportedBooks());
        assertEquals(inProgress.getDuplicateBooks(), completed.getDuplicateBooks());
        assertEquals(inProgress.getErrorCount(), completed.getErrorCount());
        assertEquals(completionMessage, completed.getMessage());
        assertTrue(completed.isCompleted());
    }

    @Test
    @DisplayName("getProcessedBooks should return the sum of imported, duplicate, and error books")
    void getProcessedBooks_shouldReturnCorrectSum() {
        // Arrange
        int importedBooks = 70;
        int duplicateBooks = 20;
        int errorCount = 10;
        ImportStatus status = new ImportStatus(100, importedBooks, duplicateBooks, errorCount);

        // Act
        int processedBooks = status.getProcessedBooks();

        // Assert
        assertEquals(importedBooks + duplicateBooks + errorCount, processedBooks);
    }

    @Test
    @DisplayName("getProgressPercentage should return correct percentage")
    void getProgressPercentage_shouldReturnCorrectPercentage() {
        // Arrange
        ImportStatus status = new ImportStatus(200, 40, 10, 10);

        // Act
        double percentage = status.getProgressPercentage();

        // Assert
        // 60 processed out of 200 = 30%
        assertEquals(0.3, percentage, 0.001);
    }

    @Test
    @DisplayName("getProgressPercentage should handle zero total books")
    void getProgressPercentage_withZeroTotal_shouldHandleGracefully() {
        // Arrange
        ImportStatus status = new ImportStatus(0, 0, 0, 0);

        // Act
        double percentage = status.getProgressPercentage();

        // Assert
        assertEquals(0.0, percentage);
    }

    @Test
    @DisplayName("isSuccessful should return true for completed import with no errors")
    void isSuccessful_withNoErrors_shouldReturnTrue() {
        // Arrange
        ImportStatus status = new ImportStatus(100, 80, 20, 0, "Success", true);

        // Act & Assert
        assertTrue(status.isSuccessful());
    }

    @Test
    @DisplayName("isSuccessful should return false for import with errors")
    void isSuccessful_withErrors_shouldReturnFalse() {
        // Arrange
        ImportStatus status = new ImportStatus(100, 90, 5, 5, "Some errors", true);

        // Act & Assert
        assertFalse(status.isSuccessful());
    }

    @Test
    @DisplayName("isSuccessful should return false for incomplete import")
    void isSuccessful_incompleteImport_shouldReturnFalse() {
        // Arrange
        ImportStatus status = new ImportStatus(100, 50, 0, 0);

        // Act & Assert
        assertFalse(status.isSuccessful());
    }
}