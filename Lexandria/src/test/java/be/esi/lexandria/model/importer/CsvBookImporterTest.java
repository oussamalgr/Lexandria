package be.esi.lexandria.model.importer;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.repository.DataAccessFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CsvBookImporterTest {

    @Mock
    private DataAccessFacade mockDataAccess;

    @TempDir
    Path tempDir;

    private CsvBookImporter importer;
    private final int USER_ID = 111;

    @BeforeEach
    void setUp() {
        importer = new CsvBookImporter(mockDataAccess, USER_ID);
    }

    @Test
    @DisplayName("ImportBooks should handle a valid CSV file with header")
    void importBooks_validCsvWithHeader_shouldImportSuccessfully() throws IOException {
        // Arrange
        File csvFile = createTestCsvFile(true, 3);

        // Mock responses for successful import
        when(mockDataAccess.findBookById(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.findUserBookByID(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.saveBook(any(Book.class))).thenReturn(true);
        when(mockDataAccess.saveUserBook(any(UserBook.class))).thenReturn(true);

        // Act
        ImportStatus result = importer.importBooks(csvFile);

        // Assert
        assertTrue(result.isCompleted());
        assertEquals(3, result.getTotalBooks());
        assertEquals(3, result.getImportedBooks());
        assertEquals(0, result.getDuplicateBooks());
        assertEquals(0, result.getErrorCount());

        // Verify interactions with DataAccessFacade
        verify(mockDataAccess, times(3)).findBookById(anyLong());
        verify(mockDataAccess, times(3)).findUserBookByID(anyLong());
        verify(mockDataAccess, times(3)).saveBook(any(Book.class));
        verify(mockDataAccess, times(3)).saveUserBook(any(UserBook.class));
    }

    @Test
    @DisplayName("ImportBooks should handle a valid CSV file without header")
    void importBooks_validCsvWithoutHeader_shouldImportSuccessfully() throws IOException {
        // Arrange
        File csvFile = createTestCsvFile(false, 2);

        // Mock responses for successful import
        when(mockDataAccess.findBookById(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.findUserBookByID(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.saveBook(any(Book.class))).thenReturn(true);
        when(mockDataAccess.saveUserBook(any(UserBook.class))).thenReturn(true);

        // Act
        ImportStatus result = importer.importBooks(csvFile);

        // Assert
        assertTrue(result.isCompleted());
        assertEquals(2, result.getTotalBooks());
        assertEquals(2, result.getImportedBooks());

        // Verify correct number of interactions
        verify(mockDataAccess, times(2)).saveBook(any(Book.class));
        verify(mockDataAccess, times(2)).saveUserBook(any(UserBook.class));
    }

    @Test
    @DisplayName("ImportBooks should handle duplicate books")
    void importBooks_duplicateBooks_shouldTrackDuplicates() throws IOException {
        // Arrange
        File csvFile = createTestCsvFile(true, 2);

        // Mock responses for duplicate books
        when(mockDataAccess.findBookById(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.findUserBookByID(anyLong())).thenReturn(Optional.of(new UserBook(9782081404328L, USER_ID)));
        when(mockDataAccess.saveBook(any(Book.class))).thenReturn(true);

        // Act
        ImportStatus result = importer.importBooks(csvFile);

        // Assert
        assertTrue(result.isCompleted());
        assertEquals(2, result.getTotalBooks());
        assertEquals(0, result.getImportedBooks());
        assertEquals(2, result.getDuplicateBooks());

        // Verify interactions
        verify(mockDataAccess, times(2)).findBookById(anyLong());
        verify(mockDataAccess, times(2)).findUserBookByID(anyLong());
        verify(mockDataAccess, never()).saveUserBook(any(UserBook.class));
    }

    @Test
    @DisplayName("ImportBooks should handle errors during saving")
    void importBooks_saveErrors_shouldTrackErrors() throws IOException {
        // Arrange
        File csvFile = createTestCsvFile(true, 3);

        // Mock responses to simulate errors
        when(mockDataAccess.findBookById(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.findUserBookByID(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.saveBook(any(Book.class))).thenReturn(true);
        when(mockDataAccess.saveUserBook(any(UserBook.class))).thenReturn(false); // Simulate save failure

        // Act
        ImportStatus result = importer.importBooks(csvFile);

        // Assert
        assertTrue(result.isCompleted());
        assertEquals(3, result.getTotalBooks());
        assertEquals(0, result.getImportedBooks());
        assertEquals(0, result.getDuplicateBooks());
        assertEquals(3, result.getErrorCount());
    }

    @Test
    @DisplayName("ImportBooks should call progress callback with updates")
    void importBooks_withProgressCallback_shouldUpdateProgress() throws IOException {
        // Arrange
        File csvFile = createTestCsvFile(true, 5);
        AtomicInteger callbackCount = new AtomicInteger(0);

        // Create a progress callback that counts calls
        Consumer<ImportStatus> progressCallback = status -> {
            callbackCount.incrementAndGet();
            assertNotNull(status);
            // Status should reflect ongoing progress
            assertFalse(status.isCompleted());
        };

        // Mock responses for successful import
        when(mockDataAccess.findBookById(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.findUserBookByID(anyLong())).thenReturn(Optional.empty());
        when(mockDataAccess.saveBook(any(Book.class))).thenReturn(true);
        when(mockDataAccess.saveUserBook(any(UserBook.class))).thenReturn(true);

        // Act
        ImportStatus result = importer.importBooks(csvFile, progressCallback);

        // Assert
        assertTrue(result.isCompleted());
        assertTrue(callbackCount.get() > 0, "Progress callback should be called at least once");
    }

    @Test
    @DisplayName("ImportBooks should handle invalid CSV format gracefully")
    void importBooks_invalidCsvFormat_shouldHandleGracefully() throws IOException {
        // Arrange
        File invalidCsv = createInvalidCsvFile();

        // Act
        ImportStatus result = importer.importBooks(invalidCsv);

        // Assert
        assertTrue(result.isCompleted());
        assertEquals(0, result.getImportedBooks());
        assertEquals(0, result.getErrorCount());

        // Verify no interactions with the repository
        verify(mockDataAccess, never()).saveBook(any(Book.class));
        verify(mockDataAccess, never()).saveUserBook(any(UserBook.class));
    }

    @Test
    @DisplayName("ImportBooks should handle empty CSV file")
    void importBooks_emptyCsvFile_shouldHandleGracefully() throws IOException {
        // Arrange
        File emptyCsv = createEmptyCsvFile();

        // Act
        ImportStatus result = importer.importBooks(emptyCsv);

        // Assert
        assertTrue(result.isCompleted());
        assertEquals(0, result.getTotalBooks());
        assertEquals(0, result.getImportedBooks());

        // Verify no interactions with the repository
        verify(mockDataAccess, never()).saveBook(any(Book.class));
        verify(mockDataAccess, never()).saveUserBook(any(UserBook.class));
    }

    private File createTestCsvFile(boolean includeHeader, int numRows) throws IOException {
        File csvFile = tempDir.resolve("test_import.csv").toFile();

        try (FileWriter writer = new FileWriter(csvFile)) {
            // Write header if needed
            if (includeHeader) {
                writer.write("isbn,title,publish_date,author,summary,cover_url,pages,publisher\n");
            }

            // Write data rows
            for (int i = 0; i < numRows; i++) {
                long isbn = 9782081404328L + i;
                writer.write(String.format("%d,Test Book %d,2023-01-01,Test Author,Test Summary," +
                                "https://covers.openlibrary.org/b/id/12039210-S.jpg,200,Test Publisher\n",
                        isbn, i + 1));
            }
        }

        return csvFile;
    }

    private File createInvalidCsvFile() throws IOException {
        File csvFile = tempDir.resolve("invalid.csv").toFile();

        try (FileWriter writer = new FileWriter(csvFile)) {
            writer.write("This is not a valid CSV format\n");
            writer.write("Missing required columns and values\n");
        }

        return csvFile;
    }

    private File createEmptyCsvFile() throws IOException {
        File csvFile = tempDir.resolve("empty.csv").toFile();

        try (FileWriter writer = new FileWriter(csvFile)) {
            // Optionally write just a header
            writer.write("isbn,title,publish_date,author,summary,cover_url,pages,publisher\n");
        }

        return csvFile;
    }
}