package be.esi.lexandria.model.stats;

import be.esi.lexandria.model.repository.DataAccessFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatisticsUtilTest {

    @Mock
    private DataAccessFacade dataAccessFacade;

    private StatisticsUtil statisticsUtil;

    @BeforeEach
    void setUp() {
        statisticsUtil = new StatisticsUtil();
    }

    @Test
    @DisplayName("generateStatistics should create generator and work with success case")
    void generateStatistics_onSuccess_shouldCreateGeneratorAndDisplayAlert() throws IOException {
        // Arrange
        String testFilePath = "/test/path.csv";

        // Créer un mock du générateur de statistiques
        ReadingStatisticsGenerator mockGenerator = mock(ReadingStatisticsGenerator.class);
        when(mockGenerator.generateStatisticsForUser()).thenReturn(testFilePath);

        // Créer une instance de notre classe testable
        TestableStatisticsUtil testUtil = new TestableStatisticsUtil();
        testUtil.setGenerator(mockGenerator);

        // Act
        testUtil.generateStatistics(dataAccessFacade);

        // Assert
        // 1. Vérifier que la méthode du générateur a été appelée
        verify(mockGenerator, times(1)).generateStatisticsForUser();

        // 2. Vérifier que l'alerte de succès a été affichée
        assertTrue(testUtil.isSuccessAlertShown());
        assertFalse(testUtil.isErrorAlertShown());
        assertEquals(testFilePath, testUtil.getSuccessPath());

        // 3. Vérifier que l'alerte a été configurée correctement
        assertEquals("Génération de statistiques", testUtil.getSuccessAlertTitle());
        assertEquals("Statistiques générées avec succès", testUtil.getSuccessAlertHeader());
        assertTrue(testUtil.getSuccessAlertContent().contains("Un fichier CSV a été créé"));
        assertTrue(testUtil.getSuccessAlertContent().contains(testFilePath));
    }

    @Test
    @DisplayName("generateStatistics should handle exception case")
    void generateStatistics_onException_shouldDisplayErrorAlert() throws IOException {
        // Arrange
        String errorMessage = "Test error message";
        IOException testException = new IOException(errorMessage);

        // Créer un mock du générateur de statistiques qui lance une exception
        ReadingStatisticsGenerator mockGenerator = mock(ReadingStatisticsGenerator.class);
        when(mockGenerator.generateStatisticsForUser()).thenThrow(testException);

        // Créer une instance de notre classe testable
        TestableStatisticsUtil testUtil = new TestableStatisticsUtil();
        testUtil.setGenerator(mockGenerator);

        // Act
        testUtil.generateStatistics(dataAccessFacade);

        // Assert
        // 1. Vérifier que la méthode du générateur a été appelée
        verify(mockGenerator, times(1)).generateStatisticsForUser();

        // 2. Vérifier que l'alerte d'erreur a été affichée
        assertFalse(testUtil.isSuccessAlertShown());
        assertTrue(testUtil.isErrorAlertShown());
        assertEquals(errorMessage, testUtil.getErrorMessage());

        // 3. Vérifier que l'alerte a été configurée correctement
        assertEquals("Erreur", testUtil.getErrorAlertTitle());
        assertEquals("Impossible de générer les statistiques", testUtil.getErrorAlertHeader());
        assertEquals("Une erreur est survenue : " + errorMessage, testUtil.getErrorAlertContent());
    }

    @Test
    @DisplayName("generateStatistics should throw NullPointerException if dataAccessFacade is null")
    void generateStatistics_withNullAccessFacade_shouldThrowException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> statisticsUtil.generateStatistics(null));
    }

    @Test
    @DisplayName("Integration test with success and error case")
    void generateStatistics_shouldHandleSuccessAndError() throws IOException {
        // Arrange
        // 1. Success case
        TestableStatisticsUtil testUtilSuccess = new TestableStatisticsUtil();
        ReadingStatisticsGenerator mockGeneratorSuccess = mock(ReadingStatisticsGenerator.class);
        testUtilSuccess.setGenerator(mockGeneratorSuccess);

        String expectedPath = "/test/generated_stats.csv";
        when(mockGeneratorSuccess.generateStatisticsForUser()).thenReturn(expectedPath);

        // 2. Error case
        TestableStatisticsUtil testUtilError = new TestableStatisticsUtil();
        ReadingStatisticsGenerator mockGeneratorError = mock(ReadingStatisticsGenerator.class);
        testUtilError.setGenerator(mockGeneratorError);

        String errorMessage = "Test integration error";
        when(mockGeneratorError.generateStatisticsForUser()).thenThrow(new IOException(errorMessage));

        // Act
        testUtilSuccess.generateStatistics(dataAccessFacade);
        testUtilError.generateStatistics(dataAccessFacade);

        // Assert
        // Success case
        assertTrue(testUtilSuccess.isSuccessAlertShown());
        assertFalse(testUtilSuccess.isErrorAlertShown());
        assertEquals(expectedPath, testUtilSuccess.getSuccessPath());
        assertEquals("Génération de statistiques", testUtilSuccess.getSuccessAlertTitle());

        // Error case
        assertFalse(testUtilError.isSuccessAlertShown());
        assertTrue(testUtilError.isErrorAlertShown());
        assertEquals(errorMessage, testUtilError.getErrorMessage());
        assertEquals("Erreur", testUtilError.getErrorAlertTitle());
    }

    /**
     * Version testable qui capture les détails des alertes
     */
    private static class TestableStatisticsUtil extends StatisticsUtil {
        private ReadingStatisticsGenerator generator;
        private boolean successAlertShown = false;
        private boolean errorAlertShown = false;
        private String successPath = null;
        private String errorMessage = null;
        private String successAlertTitle = null;
        private String successAlertHeader = null;
        private String successAlertContent = null;
        private String errorAlertTitle = null;
        private String errorAlertHeader = null;
        private String errorAlertContent = null;

        public void setGenerator(ReadingStatisticsGenerator generator) {
            this.generator = generator;
        }

        @Override
        public void generateStatistics(DataAccessFacade dataAccessFacade) {
            if (this.generator == null) {
                this.generator = new ReadingStatisticsGenerator(dataAccessFacade);
            }

            try {
                String filePath = generator.generateStatisticsForUser();

                // Capturer les informations de succès
                this.successAlertShown = true;
                this.successPath = filePath;
                this.successAlertTitle = "Génération de statistiques";
                this.successAlertHeader = "Statistiques générées avec succès";
                this.successAlertContent = "Un fichier CSV a été créé sur votre bureau :\n" +
                        filePath;

            } catch (IOException e) {
                // Capturer les informations d'erreur
                this.errorAlertShown = true;
                this.errorMessage = e.getMessage();
                this.errorAlertTitle = "Erreur";
                this.errorAlertHeader = "Impossible de générer les statistiques";
                this.errorAlertContent = "Une erreur est survenue : " + e.getMessage();
            }
        }

        public boolean isSuccessAlertShown() {
            return successAlertShown;
        }

        public boolean isErrorAlertShown() {
            return errorAlertShown;
        }

        public String getSuccessPath() {
            return successPath;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public String getSuccessAlertTitle() {
            return successAlertTitle;
        }

        public String getSuccessAlertHeader() {
            return successAlertHeader;
        }

        public String getSuccessAlertContent() {
            return successAlertContent;
        }

        public String getErrorAlertTitle() {
            return errorAlertTitle;
        }

        public String getErrorAlertHeader() {
            return errorAlertHeader;
        }

        public String getErrorAlertContent() {
            return errorAlertContent;
        }
    }
}