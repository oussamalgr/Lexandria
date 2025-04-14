package be.esi.lexandria.model.stats;

import be.esi.lexandria.model.stats.ReadingStatisticsGenerator;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.io.File;
import java.io.IOException;

/**
 * Classe utilitaire pour générer des statistiques de lecture.
 * Peut être utilisée depuis les présentateurs (MVP) pour répondre aux clics
 * sur les boutons dans l'interface utilisateur.
 */
public class StatisticsUtil {

    /**
     * Génère les statistiques de lecture pour un utilisateur et affiche une alerte
     * informant l'utilisateur du résultat.
     *
     * @param userId L'identifiant de l'utilisateur pour lequel générer les statistiques
     */
    public static void generateStatistics(int userId) {
        try {
            String filePath = ReadingStatisticsGenerator.generateStatisticsForUser(userId);
            showSuccessAlert(filePath);
        } catch (IOException e) {
            showErrorAlert(e.getMessage());
        }
    }

    /**
     * Affiche une alerte informant l'utilisateur que la génération a réussi.
     *
     * @param filePath Chemin vers le fichier généré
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
     * Affiche une alerte informant l'utilisateur qu'une erreur est survenue.
     *
     * @param errorMessage Message d'erreur à afficher
     */
    private static void showErrorAlert(String errorMessage) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Impossible de générer les statistiques");
        alert.setContentText("Une erreur est survenue : " + errorMessage);
        alert.showAndWait();
    }
}