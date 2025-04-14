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
        this.view = new CsvImportView(stage, importButton, progressBar,
                statusLabel, importedLabel, duplicateLabel, errorLabel);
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

        // Créer l'importateur
        CsvBookImporter importer = new CsvBookImporter(bookRepository, userBookRepository, userId);
        this.executorService = Executors.newWorkStealingPool();

        // Soumettre la tâche d'importation au WorkStealingPool
        executorService.submit(() -> {
            try {
                // Exécuter l'importation avec le callback de progression
                ImportStatus result = importer.importBooks(selectedFile, status -> {
                    // Ici nous devons utiliser Platform.runLater ou équivalent pour mettre à jour l'UI
                    // depuis un thread différent
                    Platform.runLater(() -> {
                        view.updateProgress(
                                status.getProcessedBooks(),
                                status.getTotalBooks(),
                                status.getImportedBooks(),
                                status.getDuplicateBooks(),
                                status.getErrorCount()
                        );
                    });
                });

                // Traiter le résultat sur le thread UI
                Platform.runLater(() -> {
                    // Traiter le résultat de l'importation
                    if (result.isCompleted() && result.getErrorCount() == 0 && result.getTotalBooks() > 0) {
                        view.showSuccess(String.format(
                                "Import terminé : %d livres importés, %d livres déjà présents.",
                                result.getImportedBooks(), result.getDuplicateBooks()
                        ));
                    } else if (result.getErrorCount() > 0) {
                        view.showError(String.format(
                                "Import terminé avec des erreurs : %d livres importés, %d erreurs.",
                                result.getImportedBooks(), result.getErrorCount()
                        ));
                    } else {
                        view.showError("Aucun livre importé. Vérifiez le format du fichier CSV.");
                    }

                    // Réactiver le bouton d'importation
                    view.setImportButtonEnabled(true);
                });
            } catch (Exception ex) {
                // Gérer les exceptions sur le thread UI
                Platform.runLater(() -> {
                    view.showError("Erreur lors de l'importation : " + ex.getMessage());
                    view.setImportButtonEnabled(true);
                });
            } finally {
                // Fermer l'ExecutorService après l'exécution de la tâche
                shutdown();
            }
        });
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