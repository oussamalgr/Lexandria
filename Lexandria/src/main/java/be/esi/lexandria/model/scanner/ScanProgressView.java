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
        Platform.runLater(this::createAndDisplayProgressBox);
    }

    /**
     * Crée et affiche la boîte de progression
     */
    private void createAndDisplayProgressBox() {
        try {
            removeExistingProgressBox();
            createProgressBox();
            addComponentsToProgressBox();
            addProgressBoxToParent();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Supprime une boîte de progression existante si présente
     */
    private void removeExistingProgressBox() {
        if (progressBox != null) {
            parentPane.getChildren().remove(progressBox);
        }
    }

    /**
     * Crée une nouvelle boîte de progression
     */
    private void createProgressBox() {
        progressBox = new HBox(10);
        configureProgressBoxStyle();
    }

    /**
     * Configure le style de la boîte de progression
     */
    private void configureProgressBoxStyle() {
        progressBox.setAlignment(Pos.CENTER);
        progressBox.setPadding(new Insets(5, 10, 5, 10));
        progressBox.setStyle("-fx-background-color: #336699; -fx-background-radius: 5;");
    }

    /**
     * Ajoute les composants à la boîte de progression
     */
    private void addComponentsToProgressBox() {
        ProgressIndicator indicator = createProgressIndicator();
        statusLabel = createStatusLabel();
        Button cancelButton = createCancelButton();

        progressBox.getChildren().addAll(indicator, statusLabel, cancelButton);
    }

    /**
     * Crée un indicateur de progression
     */
    private ProgressIndicator createProgressIndicator() {
        ProgressIndicator indicator = new ProgressIndicator();
        indicator.setPrefSize(20, 20);
        indicator.setStyle("-fx-progress-color: white;");
        return indicator;
    }

    /**
     * Crée une étiquette de statut
     */
    private Label createStatusLabel() {
        Label label = new Label("Scan en cours...");
        label.setStyle("-fx-text-fill: white;");
        return label;
    }

    /**
     * Crée un bouton d'annulation
     */
    private Button createCancelButton() {
        Button cancelButton = new Button("×");
        cancelButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold;");
        cancelButton.setOnAction(e -> executeCancelAction());
        return cancelButton;
    }

    /**
     * Exécute l'action d'annulation si elle existe
     */
    private void executeCancelAction() {
        if (cancelAction != null) {
            cancelAction.run();
        }
    }

    /**
     * Ajoute la boîte de progression au conteneur parent
     */
    private void addProgressBoxToParent() {
        parentPane.getChildren().add(progressBox);
    }

    /**
     * Met à jour le message de statut
     * @param message Le nouveau message
     */
    public void updateStatus(String message) {
        Platform.runLater(() -> updateStatusLabelText(message));
    }

    /**
     * Met à jour le texte de l'étiquette de statut
     * @param message Le nouveau message
     */
    private void updateStatusLabelText(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    /**
     * Cache l'indicateur de progression
     */
    public void hideProgress() {
        Platform.runLater(this::removeProgressBox);
    }

    /**
     * Supprime la boîte de progression du conteneur parent
     */
    private void removeProgressBox() {
        if (progressBox != null && parentPane.getChildren().contains(progressBox)) {
            parentPane.getChildren().remove(progressBox);
            progressBox = null;
        }
    }
}