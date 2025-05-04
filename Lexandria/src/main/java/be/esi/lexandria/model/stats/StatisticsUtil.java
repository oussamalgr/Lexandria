package be.esi.lexandria.model.stats;

import be.esi.lexandria.model.repository.DataAccessFacade;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.io.File;
import java.io.IOException;

/**
 * Utility class for generating reading statistics.
 * <p>
 * This class serves as a bridge between the UI and the statistics generation logic.
 */
public class StatisticsUtil {

    /**
     * Generates reading statistics for a user and displays an alert
     * informing the user of the result.
     * <p>
     * This method creates a ReadingStatisticsGenerator, uses it to generate
     * statistics, and then displays an appropriate alert to the user based
     * on the success or failure of the operation.
     * </p>
     *
     * @param dataAccessFacade The data access facade used to retrieve reading statistics
     */
    public void generateStatistics(DataAccessFacade dataAccessFacade) {
        try {
            ReadingStatisticsGenerator generator = new ReadingStatisticsGenerator(dataAccessFacade);
            String filePath = generator.generateStatisticsForUser();
            showSuccessAlert(filePath);
        } catch (IOException e) {
            showErrorAlert(e.getMessage());
        }
    }

    /**
     * Displays an alert informing the user that the statistics generation succeeded.
     * <p>
     * The alert includes the name of the generated CSV file.
     * </p>
     *
     * @param filePath Path to the generated CSV file
     */
    private static void showSuccessAlert(String filePath) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Génération de statistiques");
        alert.setHeaderText("Statistiques générées avec succès");
        alert.setContentText("Un fichier CSV a été créé sur votre bureau :\n" +
                new File(filePath).getName());
        alert.showAndWait();
    }

    /**
     * Displays an alert informing the user that an error occurred during
     * statistics generation.
     * <p>
     * The alert includes the error message.
     * </p>
     *
     * @param errorMessage The error message to display
     */
    private static void showErrorAlert(String errorMessage) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Impossible de générer les statistiques");
        alert.setContentText("Une erreur est survenue : " + errorMessage);
        alert.showAndWait();
    }
}