package be.esi.lexandria.model.importer;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class CsvImportView {
    private final Button importButton;
    private final ProgressBar progressBar;
    private final Label statusLabel;
    private final Label importedLabel;
    private final Label duplicateLabel;
    private final Label errorLabel;
    private final Stage stage;

    /**
     * Constructeur qui prend toutes les références aux composants UI
     */
    public CsvImportView(Stage stage, Button importButton, ProgressBar progressBar,
                             Label statusLabel, Label importedLabel,
                             Label duplicateLabel, Label errorLabel) {
        this.stage = stage;
        this.importButton = importButton;
        this.progressBar = progressBar;
        this.statusLabel = statusLabel;
        this.importedLabel = importedLabel;
        this.duplicateLabel = duplicateLabel;
        this.errorLabel = errorLabel;

        // Initialiser l'état des composants UI
        progressBar.setProgress(0);
        statusLabel.setText("Prêt à importer, le format doit être : isbn, title, date de publication, author...");
        importedLabel.setText("0");
        duplicateLabel.setText("0");
        errorLabel.setText("0");
    }

    public File showFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner un fichier CSV");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
        );
        return fileChooser.showOpenDialog(stage);
    }

    public void updateProgress(int processedBooks, int totalBooks, int importedBooks, int duplicateBooks, int errorCount) {
        // S'assurer que les mises à jour de l'interface sont effectuées sur le thread JavaFX
        Platform.runLater(() -> {
            double progress = totalBooks > 0 ? (double) processedBooks / totalBooks : 0;
            progressBar.setProgress(progress);
            statusLabel.setText(String.format("Traitement: %d/%d", processedBooks, totalBooks));
            importedLabel.setText(String.valueOf(importedBooks));
            duplicateLabel.setText(String.valueOf(duplicateBooks));
            errorLabel.setText(String.valueOf(errorCount));
        });
    }

    public void showSuccess(String message) {
        Platform.runLater(() -> {
            statusLabel.setText("Import terminé avec succès");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Import terminé");
            alert.setHeaderText("Importation réussie");
            alert.setContentText(message);
            alert.initOwner(stage);
            alert.showAndWait();
        });
    }

    public void showError(String message) {
        Platform.runLater(() -> {
            statusLabel.setText("Erreur lors de l'import");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur d'importation");
            alert.setHeaderText("Une erreur est survenue");
            alert.setContentText(message);
            alert.initOwner(stage);
            alert.showAndWait();
        });
    }

    public void setImportButtonEnabled(boolean enabled) {
        Platform.runLater(() -> importButton.setDisable(!enabled));
    }
}
