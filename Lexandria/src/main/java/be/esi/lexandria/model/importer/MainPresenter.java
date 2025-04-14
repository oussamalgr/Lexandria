package be.esi.lexandria.model.importer;

import be.esi.lexandria.model.repository.BookRepository;
import be.esi.lexandria.model.repository.UserBookRepository;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Presenter principal de l'application qui permet d'accéder à la fonctionnalité d'importation CSV
 */
public class MainPresenter {
    private final Stage primaryStage;
    private final BookRepository bookRepository;
    private final UserBookRepository userBookRepository;
    private final int currentUserId;

    /**
     * Constructeur
     */
    public MainPresenter(Stage primaryStage, BookRepository bookRepository,
                         UserBookRepository userBookRepository, int currentUserId) {
        this.primaryStage = primaryStage;
        this.bookRepository = bookRepository;
        this.userBookRepository = userBookRepository;
        this.currentUserId = currentUserId;
    }

    /**
     * Ouvre la fenêtre d'importation CSV
     * Cette méthode peut être appelée depuis un événement dans l'UI principale, comme un clic sur un bouton
     */
    private void openCsvImportDialog() {
        try {
            // Charger le fichier FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/csv_import_view.fxml"));
            Parent root = loader.load();

            // Récupérer le contrôleur FXML (presenter)
            CsvImportPresenter presenter = loader.getController();

            // Créer un nouveau Stage pour la fenêtre modale
            Stage importStage = new Stage();
            importStage.setTitle("Importation de livres CSV");
            importStage.setScene(new Scene(root));
            importStage.initModality(Modality.WINDOW_MODAL); // Fenêtre modale
            importStage.initOwner(primaryStage);
            importStage.setResizable(false);

            // Initialiser le presenter avec les dépendances nécessaires
            presenter.initialize(importStage, bookRepository, userBookRepository, currentUserId);

            // Configurer la fermeture de la fenêtre pour libérer les ressources
            importStage.setOnCloseRequest(event -> presenter.shutdown());

            // Afficher la fenêtre d'importation
            importStage.show();

        } catch (Exception e) {
            System.err.println("Erreur lors de l'ouverture de la fenêtre d'importation CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Exemple d'utilisation : comment appeler openCsvImportDialog
     * Cette méthode serait associée à un bouton dans l'interface principale
     */
    public void handleImportCsvButtonClick() {
        openCsvImportDialog();
    }
}