package be.esi.lexandria.model.scanner;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

/**
 * Classe dédiée à l'affichage de la progression du scan
 * Cette classe est découplée du scanner et gère seulement l'UI
 */
public class ScanProgressView {

    private final Pane parentPane;
    private HBox progressBox;
    private Label statusLabel;
    private Runnable cancelAction;

    /**
     * Constructeur
     * @param parentPane Le conteneur parent où afficher la progression
     */
    public ScanProgressView(Pane parentPane) {
        this.parentPane = parentPane;
    }

    /**
     * Définit l'action à exécuter lors de l'annulation
     * @param cancelAction Action à exécuter
     */
    public void setCancelAction(Runnable cancelAction) {
        this.cancelAction = cancelAction;
    }

    /**
     * Affiche l'indicateur de progression
     */
    public void showProgress() {
        Platform.runLater(() -> {
            try {
                // Si nous avons déjà un indicateur, le supprimer d'abord
                if (progressBox != null) {
                    parentPane.getChildren().remove(progressBox);
                }

                // Créer un nouvel indicateur
                progressBox = new HBox(10);
                progressBox.setAlignment(Pos.CENTER);
                progressBox.setPadding(new Insets(5, 10, 5, 10));
                progressBox.setStyle("-fx-background-color: #336699; -fx-background-radius: 5;");

                ProgressIndicator indicator = new ProgressIndicator();
                indicator.setPrefSize(20, 20);
                indicator.setStyle("-fx-progress-color: white;");

                statusLabel = new Label("Scan en cours...");
                statusLabel.setStyle("-fx-text-fill: white;");

                Button cancelButton = new Button("×");
                cancelButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold;");
                cancelButton.setOnAction(e -> {
                    if (cancelAction != null) {
                        cancelAction.run();
                    }
                });

                progressBox.getChildren().addAll(indicator, statusLabel, cancelButton);

                // Ajouter l'indicateur dans le parent
                parentPane.getChildren().add(progressBox);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Met à jour le message de statut
     * @param message Le nouveau message
     */
    public void updateStatus(String message) {
        Platform.runLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText(message);
            }
        });
    }

    /**
     * Cache l'indicateur de progression
     */
    public void hideProgress() {
        Platform.runLater(() -> {
            if (progressBox != null && parentPane.getChildren().contains(progressBox)) {
                parentPane.getChildren().remove(progressBox);
                progressBox = null;
            }
        });
    }
}