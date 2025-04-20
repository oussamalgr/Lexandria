package be.esi.lexandria.presenter;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.BookRepository;
import be.esi.lexandria.model.repository.UserBookRepository;
import be.esi.lexandria.model.scanner.BookInfoFetcher;
import be.esi.lexandria.model.scanner.ScanResult;
import be.esi.lexandria.model.scanner.ScannerService;
import be.esi.lexandria.view.ScannerView;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

/**
 * Presenter pour la vue du scanner
 * Gère la logique pour le scan OCR et l'entrée manuelle
 */
public class ScannerPresenter implements PropertyChangeListener {
    // Composants de la vue principale
    @FXML private Button scanOcrButton;
    @FXML private Button manualEntryButton;
    @FXML private Button cancelButton;

    // Composants de la vue OCR
    @FXML private Button chooseImageButton;
    @FXML private Button cancelScanButton;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private VBox resultBox;
    @FXML private Label isbnLabel;
    @FXML private Label titleLabel;
    @FXML private Label authorLabel;
    @FXML private Label yearLabel;
    @FXML private Label pagesLabel;

    // Composants de la vue d'entrée manuelle
    @FXML private TextField isbnField;
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField pagesField;
    @FXML private DatePicker publishDatePicker;
    @FXML private Button autoFillButton;
    @FXML private Button saveButton;
    @FXML private Button cancelEntryButton;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private Label statusLabel2;

    private final ScannerView view;
    private final BookRepository bookRepository;
    private final UserBookRepository userBookRepository;
    private final ScannerService scannerService;
    private final BookInfoFetcher bookInfoFetcher;
    private final MainPresenter mainPresenter; // Référence au MainPresenter

    // État du presenter
    private FXMLLoader currentLoader;
    private Parent currentRoot;
    private Scene currentScene;
    private boolean initialViewLoaded = false;

    /**
     * Constructeur du presenter du scanner
     * @param view Vue à contrôler
     * @param bookRepository Repository des livres
     * @param userBookRepository Repository des livres de l'utilisateur
     * @param mainPresenter Référence au MainPresenter pour le scan non-bloquant
     */
    public ScannerPresenter(ScannerView view, BookRepository bookRepository,
                            UserBookRepository userBookRepository,
                            MainPresenter mainPresenter) {
        this.view = view;
        this.bookRepository = bookRepository;
        this.userBookRepository = userBookRepository;
        this.mainPresenter = mainPresenter;
        this.scannerService = new ScannerService();
        this.bookInfoFetcher = new BookInfoFetcher();

        // S'abonner aux événements du scanner
        this.scannerService.addPropertyChangeListener(this);

        // Ajouter des callbacks pour initialiser les autres vues lorsqu'elles sont affichées
        view.setOnOcrViewShown(() -> initOcrEvents());
        view.setOnManualEntryViewShown(() -> initManualEntryViewEvents());
        view.setOnChoiceViewShown(() -> initMainViewEvents());

        // Charger la vue principale
        loadChoiceView();
    }

    /**
     * Charge la vue de choix principale
     */
    private void loadChoiceView() {
        try {
            // Charger le FXML pour la vue de choix de scanner
            currentLoader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/scanner_choice.fxml"));
            currentLoader.setController(this);
            currentRoot = currentLoader.load();

            // Configurer la scène
            currentScene = new Scene(currentRoot, 400, 300);

            // Passer les références des contrôles UI à la vue
            view.setMainViewUIControls(scanOcrButton, manualEntryButton, cancelButton);

            // Afficher ou mettre à jour la scène selon l'état
            Stage stage = view.getStage();
            if (!initialViewLoaded) {
                // Premier chargement - définir le titre et afficher
                stage.setTitle("Lexandria - Scanner un livre");
                view.show(currentScene);
                initialViewLoaded = true;
            } else {
                // Chargements suivants - juste mettre à jour la scène
                stage.setScene(currentScene);
                stage.setTitle("Lexandria - Scanner un livre");
            }

            // Notifier la vue que la vue principale est affichée
            view.choiceViewShown();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la vue du scanner: " + e.getMessage());
        }
    }

    /**
     * Charge la vue OCR
     */
    private void loadOcrView() {
        try {
            // Charger le FXML pour la vue OCR
            currentLoader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/scanner_ocr.fxml"));
            currentLoader.setController(this);
            currentRoot = currentLoader.load();

            // Configurer la scène
            currentScene = new Scene(currentRoot, 500, 600);

            // Passer les références des contrôles UI à la vue
            view.setOcrViewUIControls(chooseImageButton, cancelScanButton, progressBar,
                    statusLabel, resultBox, isbnLabel, titleLabel,
                    authorLabel, yearLabel, pagesLabel);

            // Mettre à jour la vue - sans réinitialiser la modalité
            Stage stage = view.getStage();
            stage.setTitle("Lexandria - Scanner avec OCR");
            stage.setScene(currentScene);

            // Notifier la vue que la vue OCR est affichée
            view.ocrViewShown();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la vue OCR: " + e.getMessage());
        }
    }

    /**
     * Charge la vue d'entrée manuelle
     */
    private void loadManualEntryView() {
        try {
            // Charger le FXML pour la vue d'entrée manuelle
            currentLoader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/manual_entry.fxml"));
            currentLoader.setController(this);
            currentRoot = currentLoader.load();

            // Configurer la scène
            currentScene = new Scene(currentRoot, 500, 400);

            // Passer les références des contrôles UI à la vue
            view.setManualEntryUIControls(isbnField, titleField, authorField, pagesField,
                    publishDatePicker, autoFillButton, saveButton,
                    cancelEntryButton, progressIndicator, statusLabel2);

            // Mettre à jour la vue - sans réinitialiser la modalité
            Stage stage = view.getStage();
            stage.setTitle("Lexandria - Ajouter un livre manuellement");
            stage.setScene(currentScene);

            // Notifier la vue que la vue d'entrée manuelle est affichée
            view.manualEntryViewShown();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la vue d'entrée manuelle: " + e.getMessage());
        }
    }

    /**
     * Initialisation FXML
     */
    @FXML
    private void initialize() {
        // Initialisation spécifique si nécessaire
    }

    /**
     * Initialise les événements de la vue principale
     */
    private void initMainViewEvents() {
        scanOcrButton.setOnAction(this::handleScanOcrChoice);
        manualEntryButton.setOnAction(e -> loadManualEntryView());
        cancelButton.setOnAction(e -> view.close());
    }

    /**
     * Initialise les événements de la vue OCR
     */
    private void initOcrEvents() {
        chooseImageButton.setOnAction(e -> startScan());
        cancelScanButton.setOnAction(e -> loadChoiceView());
    }

    /**
     * Initialise les événements de la vue d'entrée manuelle
     */
    private void initManualEntryViewEvents() {
        autoFillButton.setOnAction(e -> autoFillBookInfo());
        saveButton.setOnAction(e -> saveManualBook());
        cancelEntryButton.setOnAction(e -> loadChoiceView());
    }

    /**
     * Gère le choix de scanner avec OCR de manière non-bloquante
     */
    private void handleScanOcrChoice(ActionEvent event) {
        // Au lieu d'ouvrir la vue OCR, ouvrir directement le sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image à scanner");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog(view.getStage());

        if (selectedFile != null) {
            // Fermer la fenêtre de choix
            view.close();

            // Déléguer le scan au MainPresenter pour un traitement non-bloquant
            mainPresenter.handleScanInMainView(selectedFile);
        }
    }

    /**
     * Démarre le scan d'un livre (maintenu pour compatibilité)
     */
    private void startScan() {
        File selectedFile = view.showImageFileChooser();

        if (selectedFile != null) {
            // Réinitialiser l'interface
            view.setResultBoxVisible(false);
            view.setChooseImageButtonDisabled(true);
            view.setCancelScanButtonDisabled(false);
            view.setProgressBarVisible(true);
            view.setStatusLabel("Analyse de l'image...");

            // Démarrer le scan
            scannerService.scan(selectedFile);
        }
    }

    /**
     * Remplit automatiquement les champs du formulaire à partir de l'ISBN
     */
    private void autoFillBookInfo() {
        String isbn = view.getIsbnFieldText().trim();

        if (isbn.isEmpty()) {
            view.showAlert(Alert.AlertType.WARNING, "ISBN manquant",
                    "Veuillez entrer un ISBN pour utiliser la complétion automatique.");
            return;
        }

        // Afficher l'indicateur de progression
        view.setProgressIndicatorVisible(true);
        view.setAutoFillButtonDisabled(true);
        view.setManualStatusLabel("Recherche en cours...");

        // Rechercher les informations du livre dans un thread séparé
        CompletableFuture.supplyAsync(() -> {
            try {
                return bookInfoFetcher.fetchBookInfo(isbn);
            } catch (Exception e) {
                e.printStackTrace();
                return new ScanResult("Erreur: " + e.getMessage());
            }
        }).thenAccept(result -> {
            // Mettre à jour l'interface dans le thread JavaFX
            Platform.runLater(() -> {
                view.setProgressIndicatorVisible(false);
                view.setAutoFillButtonDisabled(false);

                if (result.isSuccess()) {
                    view.setTitleFieldText(result.getTitle());
                    view.setAuthorFieldText(result.getAuthor());
                    view.setPagesFieldText(String.valueOf(result.getPages()));
                    view.setPublishDate(LocalDate.of(result.getYear(), 1, 1));

                    view.setManualStatusLabel("Informations récupérées avec succès");
                } else {
                    view.setManualStatusLabel("Aucune information trouvée");
                    view.showAlert(Alert.AlertType.WARNING, "Livre non trouvé",
                            "Aucune information n'a été trouvée pour cet ISBN. " +
                                    "Veuillez remplir les champs manuellement.");
                }
            });
        });
    }

    /**
     * Sauvegarde le livre ajouté manuellement
     */
    private void saveManualBook() {
        // Valider les entrées
        if (view.getTitleFieldText().trim().isEmpty() || view.getAuthorFieldText().trim().isEmpty()) {
            view.showAlert(Alert.AlertType.WARNING, "Champs obligatoires",
                    "Le titre et l'auteur sont des champs obligatoires.");
            return;
        }

        try {
            long isbn;
            try {
                isbn = Long.parseLong(view.getIsbnFieldText().trim());
            } catch (NumberFormatException e) {
                view.showAlert(Alert.AlertType.WARNING, "ISBN invalide",
                        "L'ISBN doit être un nombre valide.");
                return;
            }

            int pages;
            try {
                pages = Integer.parseInt(view.getPagesFieldText().trim());
            } catch (NumberFormatException e) {
                pages = 0;
            }

            LocalDate publishDate = view.getPublishDate();
            LocalDate addedDate = LocalDate.now();
            System.out.println("Date ajout : " + addedDate);

            // Créer le livre
            Book book = new Book(
                    isbn,
                    view.getAuthorFieldText().trim(),
                    view.getTitleFieldText().trim(),
                    "",
                    "",
                    pages,
                    "",
                    publishDate,
                    addedDate
            );

            // Enregistrer dans la base de données générale
            boolean bookSaved = bookRepository.save(book);

            if (!bookSaved) {
                // Le livre existe peut-être déjà dans la base générale
                // Vérifier s'il existe déjà dans la bibliothèque de l'utilisateur
                if (userBookRepository.findByID(isbn).isPresent()) {
                    view.showAlert(Alert.AlertType.WARNING, "Livre déjà présent",
                            "Ce livre est déjà présent dans votre bibliothèque.");
                    return;
                }
            }

            // Ajouter à la bibliothèque de l'utilisateur
            UserBook userBook = new UserBook(isbn, UserManager.getUserId());
            boolean userBookSaved = userBookRepository.save(userBook);

            if (userBookSaved) {
                view.showAlert(Alert.AlertType.INFORMATION, "Succès",
                        "Le livre a été ajouté avec succès à votre bibliothèque.");
                view.close();
            } else {
                view.showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Erreur lors de l'ajout du livre à votre bibliothèque.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            view.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Une erreur est survenue: " + e.getMessage());
        }
    }

    /**
     * Gère les événements du ScannerService
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String propertyName = evt.getPropertyName();
        Object newValue = evt.getNewValue();

        switch (propertyName) {
            case ScannerService.SCAN_STARTED:
                Platform.runLater(() -> {
                    view.setStatusLabel("Scan démarré...");
                });
                break;

            case ScannerService.SCAN_STATUS:
                Platform.runLater(() -> {
                    view.setStatusLabel((String) newValue);
                });
                break;

            case ScannerService.SCAN_COMPLETED:
                Platform.runLater(() -> {
                    ScanResult result = (ScanResult) newValue;
                    view.setStatusLabel("Scan terminé");
                    processScanResult(result);
                });
                break;

            case ScannerService.SCAN_ERROR:
                Platform.runLater(() -> {
                    view.setStatusLabel("Erreur: " + newValue);
                    view.showAlert(Alert.AlertType.ERROR, "Erreur", (String) newValue);
                    resetOcrUI();
                });
                break;
        }
    }

    /**
     * Réinitialise l'interface OCR
     */
    private void resetOcrUI() {
        view.setChooseImageButtonDisabled(false);
        view.setCancelScanButtonDisabled(false);
        view.setProgressBarVisible(false);
        view.setResultBoxVisible(false);
    }

    /**
     * Traite le résultat du scan
     */
    private void processScanResult(ScanResult result) {
        if (result.isSuccess()) {
            // Afficher les résultats
            view.updateScanResult(
                    result.getIsbn(),
                    result.getTitle(),
                    result.getAuthor(),
                    String.valueOf(result.getYear()),
                    String.valueOf(result.getPages())
            );
            view.setResultBoxVisible(true);

            // Ajouter le livre à la base de données
            try {
                long isbn = Long.parseLong(result.getIsbn());

                Book book = new Book(
                        isbn,
                        result.getAuthor(),
                        result.getTitle(),
                        "",
                        result.getCoverUrl(),
                        result.getPages(),
                        "",
                        LocalDate.of(result.getYear(), 1, 1),
                        LocalDate.now()
                );

                System.out.println("Date ajout scan : " + book.getAddedDate());

                // Sauvegarder le livre dans la base de données générale
                bookRepository.save(book);

                // Ajouter le livre à la bibliothèque de l'utilisateur
                UserBook userBook = new UserBook(isbn, UserManager.getUserId());
                userBookRepository.save(userBook);

                view.showAlert(Alert.AlertType.INFORMATION, "Succès",
                        "Livre ajouté avec succès !");

                // Fermer la fenêtre après un court délai
                CompletableFuture.runAsync(() -> {
                    try {
                        Thread.sleep(1500);
                        Platform.runLater(() -> view.close());
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                view.showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Erreur lors de l'ajout du livre: " + e.getMessage());
                resetOcrUI();
            }
        } else {
            view.showAlert(Alert.AlertType.ERROR, "Échec du scan", result.getErrorMessage());
            resetOcrUI();
        }
    }
}