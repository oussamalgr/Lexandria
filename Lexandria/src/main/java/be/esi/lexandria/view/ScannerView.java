package be.esi.lexandria.view;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;

/**
 * Vue pour le scanner et l'ajout manuel de livres
 */
public class ScannerView {
    private final Stage stage;

    // Composants de la vue principale (référencés depuis le Presenter)
    private Button scanOcrButton;
    private Button manualEntryButton;
    private Button cancelButton;

    // Composants de la vue OCR
    private Button chooseImageButton;
    private Button cancelScanButton;
    private ProgressBar progressBar;
    private Label statusLabel;
    private VBox resultBox;
    private Label isbnLabel;
    private Label titleLabel;
    private Label authorLabel;
    private Label yearLabel;
    private Label pagesLabel;

    // Composants de la vue d'entrée manuelle
    private TextField isbnField;
    private TextField titleField;
    private TextField authorField;
    private TextField pagesField;
    private DatePicker publishDatePicker;
    private Button autoFillButton;
    private Button saveButton;
    private Button cancelEntryButton;
    private ProgressIndicator progressIndicator;
    private Label statusLabel2;

    // État courant
    private boolean isOcrView = false;
    private boolean isManualView = false;

    // Callbacks pour les changements de vue
    private Runnable onChoiceViewShown;
    private Runnable onOcrViewShown;
    private Runnable onManualEntryViewShown;

    /**
     * Constructeur de la vue du scanner
     * @param stage Stage à utiliser pour cette vue
     */
    public ScannerView(Stage stage) {
        this.stage = stage;
    }

    /**
     * Définit les composants UI de la vue principale
     */
    public void setMainViewUIControls(Button scanOcrButton, Button manualEntryButton, Button cancelButton) {
        this.scanOcrButton = scanOcrButton;
        this.manualEntryButton = manualEntryButton;
        this.cancelButton = cancelButton;
    }

    /**
     * Définit les composants UI de la vue OCR
     */
    public void setOcrViewUIControls(Button chooseImageButton, Button cancelScanButton, ProgressBar progressBar,
                                     Label statusLabel, VBox resultBox, Label isbnLabel, Label titleLabel,
                                     Label authorLabel, Label yearLabel, Label pagesLabel) {
        this.chooseImageButton = chooseImageButton;
        this.cancelScanButton = cancelScanButton;
        this.progressBar = progressBar;
        this.statusLabel = statusLabel;
        this.resultBox = resultBox;
        this.isbnLabel = isbnLabel;
        this.titleLabel = titleLabel;
        this.authorLabel = authorLabel;
        this.yearLabel = yearLabel;
        this.pagesLabel = pagesLabel;
    }

    /**
     * Définit les composants UI de la vue d'entrée manuelle
     */
    public void setManualEntryUIControls(TextField isbnField, TextField titleField, TextField authorField,
                                         TextField pagesField, DatePicker publishDatePicker, Button autoFillButton,
                                         Button saveButton, Button cancelEntryButton, ProgressIndicator progressIndicator,
                                         Label statusLabel2) {
        this.isbnField = isbnField;
        this.titleField = titleField;
        this.authorField = authorField;
        this.pagesField = pagesField;
        this.publishDatePicker = publishDatePicker;
        this.autoFillButton = autoFillButton;
        this.saveButton = saveButton;
        this.cancelEntryButton = cancelEntryButton;
        this.progressIndicator = progressIndicator;
        this.statusLabel2 = statusLabel2;
    }

    /**
     * Affiche la vue de choix principale
     */
    public void show(Scene scene) {
        stage.setTitle("Lexandria - Scanner un livre");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Définit le callback à exécuter lorsque la vue principale est affichée
     */
    public void setOnChoiceViewShown(Runnable callback) {
        this.onChoiceViewShown = callback;
    }

    /**
     * Définit le callback à exécuter lorsque la vue OCR est affichée
     */
    public void setOnOcrViewShown(Runnable callback) {
        this.onOcrViewShown = callback;
    }

    /**
     * Définit le callback à exécuter lorsque la vue d'entrée manuelle est affichée
     */
    public void setOnManualEntryViewShown(Runnable callback) {
        this.onManualEntryViewShown = callback;
    }

    /**
     * Notifie que la vue principale est affichée
     */
    public void choiceViewShown() {
        // Réinitialiser les indicateurs d'état
        isOcrView = false;
        isManualView = false;

        // Exécuter le callback si défini
        if (onChoiceViewShown != null) {
            onChoiceViewShown.run();
        }
    }

    /**
     * Notifie que la vue OCR est affichée
     */
    public void ocrViewShown() {
        isOcrView = true;
        isManualView = false;

        // Initialiser les composants OCR
        if (resultBox != null) {
            resultBox.setVisible(false);
        }
        if (progressBar != null) {
            progressBar.setProgress(-1); // Indicateur indéterminé
            progressBar.setVisible(false);
        }

        // Appeler le callback si présent
        if (onOcrViewShown != null) {
            onOcrViewShown.run();
        }
    }

    /**
     * Notifie que la vue d'entrée manuelle est affichée
     */
    public void manualEntryViewShown() {
        isOcrView = false;
        isManualView = true;

        // Initialiser les composants d'entrée manuelle
        if (publishDatePicker != null) {
            publishDatePicker.setValue(LocalDate.now());
        }
        if (progressIndicator != null) {
            progressIndicator.setVisible(false);
        }

        // Appeler le callback si présent
        if (onManualEntryViewShown != null) {
            onManualEntryViewShown.run();
        }
    }

    /**
     * Méthodes d'accès pour la vue OCR
     */
    public void setProgressBarVisible(boolean visible) {
        if (isOcrView && progressBar != null) {
            progressBar.setVisible(visible);
        }
    }

    public void setProgressBarProgress(double progress) {
        if (isOcrView && progressBar != null) {
            progressBar.setProgress(progress);
        }
    }

    public void setStatusLabel(String text) {
        if (isOcrView && statusLabel != null) {
            statusLabel.setText(text);
        } else if (isManualView && statusLabel2 != null) {
            statusLabel2.setText(text);
        }
    }

    public void setResultBoxVisible(boolean visible) {
        if (isOcrView && resultBox != null) {
            resultBox.setVisible(visible);
        }
    }

    public void setChooseImageButtonDisabled(boolean disabled) {
        if (isOcrView && chooseImageButton != null) {
            chooseImageButton.setDisable(disabled);
        }
    }

    public void setCancelScanButtonDisabled(boolean disabled) {
        if (isOcrView && cancelScanButton != null) {
            cancelScanButton.setDisable(disabled);
        }
    }

    public void updateScanResult(String isbn, String title, String author, String year, String pages) {
        if (isOcrView) {
            isbnLabel.setText(isbn);
            titleLabel.setText(title);
            authorLabel.setText(author);
            yearLabel.setText(year);
            pagesLabel.setText(pages);
        }
    }

    /**
     * Méthodes d'accès pour la vue d'entrée manuelle
     */
    public String getIsbnFieldText() {
        return isbnField != null ? isbnField.getText() : "";
    }

    public String getTitleFieldText() {
        return titleField != null ? titleField.getText() : "";
    }

    public String getAuthorFieldText() {
        return authorField != null ? authorField.getText() : "";
    }

    public String getPagesFieldText() {
        return pagesField != null ? pagesField.getText() : "";
    }

    public LocalDate getPublishDate() {
        return publishDatePicker != null ? publishDatePicker.getValue() : null;
    }

    public void setIsbnFieldText(String text) {
        if (isbnField != null) {
            isbnField.setText(text);
        }
    }

    public void setTitleFieldText(String text) {
        if (titleField != null) {
            titleField.setText(text);
        }
    }

    public void setAuthorFieldText(String text) {
        if (authorField != null) {
            authorField.setText(text);
        }
    }

    public void setPagesFieldText(String text) {
        if (pagesField != null) {
            pagesField.setText(text);
        }
    }

    public void setPublishDate(LocalDate date) {
        if (publishDatePicker != null) {
            publishDatePicker.setValue(date);
        }
    }

    public void setProgressIndicatorVisible(boolean visible) {
        if (isManualView && progressIndicator != null) {
            progressIndicator.setVisible(visible);
        }
    }

    public void setManualStatusLabel(String text) {
        if (isManualView && statusLabel2 != null) {
            statusLabel2.setText(text);
        }
    }

    public void setAutoFillButtonDisabled(boolean disabled) {
        if (isManualView && autoFillButton != null) {
            autoFillButton.setDisable(disabled);
        }
    }

    /**
     * Ouvre un sélecteur de fichier pour choisir une image
     * @return Le fichier sélectionné ou null si annulé
     */
    public File showImageFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image à scanner");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );
        return fileChooser.showOpenDialog(stage);
    }

    /**
     * Affiche une boîte de dialogue d'alerte
     */
    public void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(stage);
        alert.showAndWait();
    }

    /**
     * Ferme la fenêtre
     */
    public void close() {
        stage.close();
    }

    /**
     * Renvoie le stage de cette vue
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Vérifie si la vue OCR est actuellement affichée
     */
    public boolean isOcrViewDisplayed() {
        return isOcrView;
    }

    /**
     * Vérifie si la vue d'entrée manuelle est actuellement affichée
     */
    public boolean isManualViewDisplayed() {
        return isManualView;
    }
}