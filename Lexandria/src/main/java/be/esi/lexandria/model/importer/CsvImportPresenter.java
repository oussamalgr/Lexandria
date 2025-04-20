package be.esi.lexandria.model.importer;

import be.esi.lexandria.model.repository.BookRepository;
import be.esi.lexandria.model.repository.UserBookRepository;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Presenter pour l'importation CSV, faisant également office de contrôleur FXML
 */
public class CsvImportPresenter {
    @FXML private Button importButton;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private Label importedLabel;
    @FXML private Label duplicateLabel;
    @FXML private Label errorLabel;

    private CsvImportView view;
    private BookRepository bookRepository;
    private UserBookRepository userBookRepository;
    private int userId;

    // Création d'un WorkStealingPool pour le traitement asynchrone
    private ExecutorService executorService;

    /**
     * Constructeur sans paramètres requis pour un contrôleur FXML
     */
    public CsvImportPresenter() {
        // Constructeur vide requis pour FXML
    }

    /**
     * Initialise le presenter avec les dépendances nécessaires
     * Cette méthode est appelée après la création du presenter par le FXMLLoader
     */
    public void initialize(Stage stage, BookRepository bookRepository,
                           UserBookRepository userBookRepository, int userId) {
        this.bookRepository = bookRepository;
        this.userBookRepository = userBookRepository;
        this.userId = userId;

        // Créer la vue avec ses composants UI
        initializeView(stage);
    }

    /**
     * Initialise la vue avec les composants UI
     */
    private void initializeView(Stage stage) {
        this.view = new CsvImportView(
                stage,
                importButton,
                progressBar,
                statusLabel,
                importedLabel,
                duplicateLabel,
                errorLabel
        );
    }

    /**
     * Gestionnaire d'événement pour le clic sur le bouton d'importation
     * Cette méthode est liée directement dans le FXML
     */
    @FXML
    private void handleImportButtonClick() {
        // Désactiver le bouton d'importation pendant le processus
        view.setImportButtonEnabled(false);

        // Montrer le sélecteur de fichier
        File selectedFile = view.showFileChooser();

        if (selectedFile == null) {
            view.setImportButtonEnabled(true);
            return; // L'utilisateur a annulé
        }

        // Lancer l'importation dans un thread séparé
        startImportProcess(selectedFile);
    }

    /**
     * Démarre le processus d'importation dans un thread séparé
     */
    private void startImportProcess(File selectedFile) {
        // Créer un WorkStealingPool pour l'importation
        this.executorService = Executors.newWorkStealingPool();

        // Créer l'importateur
        CsvBookImporter importer = createImporter();

        // Soumettre la tâche d'importation au WorkStealingPool
        executorService.submit(() -> executeImport(importer, selectedFile));
    }

    /**
     * Crée un importateur CSV avec les dépendances nécessaires
     */
    private CsvBookImporter createImporter() {
        return new CsvBookImporter(bookRepository, userBookRepository, userId);
    }

    /**
     * Exécute l'importation des livres
     */
    private void executeImport(CsvBookImporter importer, File selectedFile) {
        try {
            // Exécuter l'importation avec le callback de progression
            ImportStatus result = importer.importBooks(selectedFile, this::updateProgressUI);

            System.out.println("import fini : " + result);
            // Traiter le résultat sur le thread UI
            Platform.runLater(() -> handleImportResult(result));
        } catch (Exception ex) {
            // Gérer les exceptions sur le thread UI
            Platform.runLater(() -> handleImportError(ex));
        } finally {
            // Fermer l'ExecutorService après l'exécution de la tâche
            shutdown();
        }
    }

    /**
     * Met à jour l'interface utilisateur avec la progression
     */
    private void updateProgressUI(ImportStatus status) {
        Platform.runLater(() -> {
            view.updateProgress(
                    status.getProcessedBooks(),
                    status.getTotalBooks(),
                    status.getImportedBooks(),
                    status.getDuplicateBooks(),
                    status.getErrorCount()
            );
        });
    }

    /**
     * Gère le résultat de l'importation
     */
    private void handleImportResult(ImportStatus result) {
        if (result.isCompleted() && result.getErrorCount() == 0 && result.getTotalBooks() > 0) {
            showSuccessMessage(result);
        } else if (result.getErrorCount() > 0) {
            showErrorMessage(result);
        } else {
            showNoImportMessage();
        }

        // Réactiver le bouton d'importation
        view.setImportButtonEnabled(true);
    }

    /**
     * Affiche un message de succès
     */
    private void showSuccessMessage(ImportStatus result) {
        view.showSuccess(String.format(
                "Import terminé : %d livres importés, %d livres déjà présents.",
                result.getImportedBooks(), result.getDuplicateBooks()
        ));
    }

    /**
     * Affiche un message d'erreur avec le nombre d'erreurs
     */
    private void showErrorMessage(ImportStatus result) {
        view.showError(String.format(
                "Import terminé avec des erreurs : %d livres importés, %d erreurs.",
                result.getImportedBooks(), result.getErrorCount()
        ));
    }

    /**
     * Affiche un message quand aucun livre n'a été importé
     */
    private void showNoImportMessage() {
        view.showError("Aucun livre importé. Vérifiez le format du fichier CSV.");
    }

    /**
     * Gère les erreurs d'importation
     */
    private void handleImportError(Exception ex) {
        view.showError("Erreur lors de l'importation : " + ex.getMessage());
        view.setImportButtonEnabled(true);
    }

    /**
     * Libérer les ressources lors de la fermeture
     * Important d'appeler cette méthode pour éviter les fuites de mémoire
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}