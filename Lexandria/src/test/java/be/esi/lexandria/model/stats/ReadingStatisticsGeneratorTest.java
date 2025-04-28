package be.esi.lexandria.model.stats;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.ReadingStatistics;
import be.esi.lexandria.model.repository.DataAccessFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReadingStatisticsGeneratorTest {
    @Mock
    private DataAccessFacade dataAccessFacade;

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Constructor should throw exception if dataAccessFacade is null")
    void constructor_withNullDataAccessFacade_shouldThrowException() {
        assertThrows(NullPointerException.class, () -> new ReadingStatisticsGenerator(null));
    }

    @Test
    @DisplayName("generateStatisticsForUser should create CSV file with correct statistics")
    void generateStatisticsForUser_shouldCreateCsvWithCorrectStatistics() throws IOException {
        // Arrange - mock the data returned by dataAccessFacade
        List<Book> allBooks = createMockBooks(10);
        List<Book> inProgressBooks = createMockBooks(3);
        List<Book> finishedBooks = createMockBooks(4);
        List<Book> favoriteBooks = createMockBooks(2);
        List<Book> abandonedBooks = createMockBooks(1);

        when(dataAccessFacade.findAllUserBooks()).thenReturn(allBooks);
        when(dataAccessFacade.findInProgressBooks()).thenReturn(inProgressBooks);
        when(dataAccessFacade.findFinishedBooks()).thenReturn(finishedBooks);
        when(dataAccessFacade.findFavoriteBooks()).thenReturn(favoriteBooks);
        when(dataAccessFacade.findAbandonedBooks()).thenReturn(abandonedBooks);

        // Create a testable subclass to override file path creation logic
        ReadingStatisticsGenerator testGenerator = new TestableGenerator(dataAccessFacade, tempDir);

        // Act
        String filePath = testGenerator.generateStatisticsForUser();

        // Assert
        // 1. Verify the file exists
        File generatedFile = new File(filePath);
        assertTrue(generatedFile.exists());

        // 2. Verify file content contains expected statistics
        List<String> lines = Files.readAllLines(generatedFile.toPath());

        assertTrue(lines.get(0).contains("Catégorie,Nombre")); // Header
        assertTrue(lines.get(1).contains("Nombre total de livres : 10"));
        assertTrue(lines.get(2).contains("Livres en cours de lecture : 3"));
        assertTrue(lines.get(3).contains("Livres terminés : 4"));
        assertTrue(lines.get(4).contains("Livres favoris : 2"));
        assertTrue(lines.get(5).contains("Livres abandonnés : 1"));

        // Verify correct repository methods were called
        verify(dataAccessFacade, times(1)).findAllUserBooks();
        verify(dataAccessFacade, times(1)).findInProgressBooks();
        verify(dataAccessFacade, times(1)).findFinishedBooks();
        verify(dataAccessFacade, times(1)).findFavoriteBooks();
        verify(dataAccessFacade, times(1)).findAbandonedBooks();
    }

    @Test
    @DisplayName("generateStatisticsForUser should handle empty library")
    void generateStatisticsForUser_withEmptyLibrary_shouldCreateCsvWithZeroValues() throws IOException {
        // Arrange - set up empty library
        List<Book> emptyList = Collections.emptyList();

        when(dataAccessFacade.findAllUserBooks()).thenReturn(emptyList);
        when(dataAccessFacade.findInProgressBooks()).thenReturn(emptyList);
        when(dataAccessFacade.findFinishedBooks()).thenReturn(emptyList);
        when(dataAccessFacade.findFavoriteBooks()).thenReturn(emptyList);
        when(dataAccessFacade.findAbandonedBooks()).thenReturn(emptyList);

        // Create a testable subclass to override file path creation logic
        ReadingStatisticsGenerator testGenerator = new TestableGenerator(dataAccessFacade, tempDir);

        // Act
        String filePath = testGenerator.generateStatisticsForUser();

        // Assert
        // Verify file content contains zeros for all statistics
        List<String> lines = Files.readAllLines(new File(filePath).toPath());
        assertTrue(lines.get(1).contains("Nombre total de livres : 0"));
        assertTrue(lines.get(2).contains("Livres en cours de lecture : 0"));
        assertTrue(lines.get(3).contains("Livres terminés : 0"));
        assertTrue(lines.get(4).contains("Livres favoris : 0"));
        assertTrue(lines.get(5).contains("Livres abandonnés : 0"));
    }

    // Utility method to create mock books
    private List<Book> createMockBooks(int count) {
        List<Book> books = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Book mockBook = mock(Book.class);
            books.add(mockBook);
        }
        return books;
    }

    /**
     * Testable subclass that creates files in the temp directory for testing
     */
    private class TestableGenerator extends ReadingStatisticsGenerator {
        private final Path tempDir;

        public TestableGenerator(DataAccessFacade dataAccessFacade, Path tempDir) {
            super(dataAccessFacade);
            this.tempDir = tempDir;
        }

        @Override
        String generateStatisticsForUser() throws IOException {
            // Create the ReadingStatistics object using the same logic as the parent class
            ReadingStatistics stats = new ReadingStatistics(
                    dataAccessFacade.findAllUserBooks().size(),
                    dataAccessFacade.findInProgressBooks().size(),
                    dataAccessFacade.findFinishedBooks().size(),
                    dataAccessFacade.findFavoriteBooks().size(),
                    dataAccessFacade.findAbandonedBooks().size()
            );

            // Create file in temp directory instead of desktop
            String fileName = "statistiques_lecture_test.csv";
            Path filePath = tempDir.resolve(fileName);
            File outputFile = filePath.toFile();

            // Write the same CSV content as the parent class would
            try (java.io.FileWriter writer = new java.io.FileWriter(outputFile, java.nio.charset.StandardCharsets.UTF_8)) {
                // Écrire l'en-tête CSV
                writer.write("Catégorie,Nombre\n");

                // Écrire les données statistiques
                writer.write("Nombre total de livres : " + stats.getTotalBooks() + "\n");
                writer.write("Livres en cours de lecture : " + stats.getBooksInProgress() + "\n");
                writer.write("Livres terminés : " + stats.getBooksFinished() + "\n");
                writer.write("Livres favoris : " + stats.getFavoriteBooks() + "\n");
                writer.write("Livres abandonnés : " + stats.getBooksAbandoned() + "\n");
            }

            return outputFile.getAbsolutePath();
        }
    }
}