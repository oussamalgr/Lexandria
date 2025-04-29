package be.esi.lexandria.presenter;

import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.importer.CsvImportPresenter;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.BookRepository;
import be.esi.lexandria.model.repository.ReadingStatus;
import be.esi.lexandria.model.repository.UserBookRepository;
import be.esi.lexandria.model.scanner.ScanProgressView;
import be.esi.lexandria.model.scanner.ScanResult;
import be.esi.lexandria.model.scanner.ScannerService;
import be.esi.lexandria.model.stats.StatisticsUtil;
import be.esi.lexandria.view.BookDetailView;
import be.esi.lexandria.view.LoginView;
import be.esi.lexandria.view.MainView;
import be.esi.lexandria.view.ScannerView;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Presenter pour la vue principale
 * Gère la logique de l'application principale
 */
public class MainPresenter {
    // Composants FXML
    @FXML private BorderPane mainPane;
    @FXML private VBox leftPane;
    @FXML private VBox rightPane;
    @FXML private BorderPane centerPane;
    @FXML private HBox topPane;

    // Filtres
    @FXML private Button allBooksButton;
    @FXML private Button toReadButton;
    @FXML private Button inProgressButton;
    @FXML private Button finishedButton;
    @FXML private Button abandonedButton;
    @FXML private Button favoriteButton;

    // Recherche
    @FXML private ComboBox<String> filterComboBox;
    @FXML private TextField searchField;
    @FXML private Button searchButton;

    // Actions
    @FXML private Button scanButton;
    @FXML private Button importButton;
    @FXML private Button statsButton;
    @FXML private Button logoutButton;

    // Affichage des livres
    @FXML private ScrollPane booksScrollPane;
    @FXML private VBox booksListView;

    // Pagination
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Label pageInfoLabel;

    // Recommandations
    @FXML private Button refreshButton;
    @FXML private ScrollPane recommendationsScrollPane;
    @FXML private VBox recommendationsBox;

    private final MainView view;
    private final DataAccessFacade dataAccessFacade;

    // Visualisation des résultats du scan
    private ScanProgressView scanProgressView;

    // Données de livres
    private ObservableList<Book> userBooks;
    private FilteredList<Book> filteredBooks;
    private List<Book> recommendedBooks;

    // État de pagination
    private int currentPage = 0;
    private final int BOOKS_PER_PAGE = 4;

    //Image par défaut pour les images sans couverture
    private static final String DEFAULT_COVER = BookDetailPresenter.class.getResource("/be/esi/lexandria/lexandria/default_image/book-cover-unavailable.png").toString();



    /**
     * Constructeur du presenter principal
     * @param view Vue à contrôler
     * @param dataAccessFacade Facade d'accès aux données
     */
    public MainPresenter(MainView view, DataAccessFacade dataAccessFacade) {
        this.view = view;
        this.dataAccessFacade = dataAccessFacade;
        this.userBooks = FXCollections.observableArrayList();
        this.filteredBooks = new FilteredList<>(userBooks);
        this.recommendedBooks = new ArrayList<>();

        // Charger le FXML et initialiser la vue
        loadFXML();
    }

    /**
     * Charge et initialise le FXML
     */
    private void loadFXML() {
        try {
            // Charger le FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/main.fxml"));
            loader.setController(this);
            Parent root = loader.load();
            // Configurer la scène
            Scene scene = new Scene(root, 1500, 800);
            // Passer les références des contrôles UI à la vue
            view.setUIControls(mainPane, leftPane, rightPane, centerPane, topPane,
                    allBooksButton, toReadButton, inProgressButton, finishedButton,
                    abandonedButton, favoriteButton, filterComboBox, searchField,
                    searchButton, scanButton, importButton, statsButton, logoutButton,
                    booksScrollPane, booksListView, previousButton, nextButton,
                    pageInfoLabel, refreshButton, recommendationsScrollPane, recommendationsBox);
            // Afficher la scène
            view.show(scene);
            // Initialiser les événements et les données après le chargement FXML
            // Initialiser le scan progress view dans topPane
            this.scanProgressView = new ScanProgressView(topPane);
            initView();
            loadBooks();
            displayBooksInCenter();
            updateRecommendations();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la vue principale: " + e.getMessage());
        }
    }

    /**
     * Initialisation FXML
     */
    @FXML
    private void initialize() {
        // Initialisation des composants si nécessaire
    }

    /**
     * Initialise la vue et ses événements
     */
    private void initView() {
        // Initialiser les événements
        allBooksButton.setOnAction(e -> {
            applyStatusFilter(null);
            resetPagination();
        });

        toReadButton.setOnAction(e -> {
            applyStatusFilter(ReadingStatus.TO_READ);
            resetPagination();
        });

        inProgressButton.setOnAction(e -> {
            applyStatusFilter(ReadingStatus.IN_PROGRESS);
            resetPagination();
        });

        finishedButton.setOnAction(e -> {
            applyStatusFilter(ReadingStatus.FINISHED);
            resetPagination();
        });

        abandonedButton.setOnAction(e -> {
            applyStatusFilter(ReadingStatus.ABANDONED);
            resetPagination();
        });

        favoriteButton.setOnAction(e -> {
            applyFavoriteFilter();
            resetPagination();
        });

        previousButton.setOnAction(e -> navigateToPreviousPage());
        nextButton.setOnAction(e -> navigateToNextPage());

        scanButton.setOnAction(e -> openScannerView());
        importButton.setOnAction(e -> openImporterView());
        statsButton.setOnAction(e -> generateStatistics());

        logoutButton.setOnAction(e -> {
            dataAccessFacade.logout();
            openLoginView();
        });

        searchButton.setOnAction(e -> {
            applySearchFilter();
            resetPagination();
        });

        refreshButton.setOnAction(e -> updateRecommendations());

        // Initialiser la ComboBox de filtres
        view.initializeFilterComboBox(Arrays.asList("ISBN", "Titre", "Auteur"));
    }

    /**
     * Charge les livres de l'utilisateur
     */
    private void loadBooks() {
        // Charger les livres depuis la base de données
        List<Book> books = dataAccessFacade.findAllUserBooks();
        userBooks.clear();
        userBooks.addAll(books);

    }

    /**
     * Affiche les livres dans la zone centrale
     */
    private void displayBooksInCenter() {
        // Calculer les livres à afficher sur la page actuelle
        int totalBooks = filteredBooks.size();
        int startIndex = currentPage * BOOKS_PER_PAGE;
        int endIndex = Math.min(startIndex + BOOKS_PER_PAGE, totalBooks);
        List<HBox> bookPanes = new ArrayList<>();
        if (totalBooks == 0) {
            // Aucun livre à afficher
            Label noBookLabel = new Label("Aucun livre trouvé");
            noBookLabel.setStyle("-fx-text-fill: #FFFFFF;");
            HBox emptyPane = new HBox(noBookLabel);
            emptyPane.setAlignment(Pos.CENTER);
            bookPanes.add(emptyPane);
        } else {
            // Ajouter chaque livre à la liste
            for (int i = startIndex; i < endIndex; i++) {
                Book book = filteredBooks.get(i);
                HBox bookPane = createBookPane(book);
                bookPanes.add(bookPane);
            }
        }
        // Mettre à jour la vue
        view.updateBooksList(bookPanes);
        updatePaginationControls();
    }

    /**
     * Crée un panneau pour afficher un livre
     */
    private HBox createBookPane(Book book) {
        // Conteneur principal
        HBox bookPane = new HBox(15);
        bookPane.setPadding(new Insets(10));
        bookPane.setAlignment(Pos.CENTER_LEFT);
        bookPane.setStyle("-fx-border-color: #2E3A4A;-fx-border-radius: 5; -fx-background-color: #1E293A;");

        // Image de couverture
        ImageView coverView = new ImageView();
        try {
            Image coverImage = new Image(book.getImage(), true);
            coverView.setImage(coverImage);
        } catch (Exception e) {
            // Image par défaut si erreur
            Image defaultPicture = new Image(DEFAULT_COVER,true);
            coverView.setImage(defaultPicture);
        }
        coverView.setFitWidth(80);
        coverView.setFitHeight(120);
        coverView.setPreserveRatio(true);

        // Informations du livre
        VBox infoBox = new VBox(5);

        infoBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        Label titleLabel = new Label(book.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #FFFFFF");
        titleLabel.setWrapText(true);

        Label authorLabel = new Label("par " + book.getAuthor());
        authorLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #FFFFFF");

        Label detailsLabel = new Label(book.getNbPages() + " pages • " +
                (book.getPublishDate() != null ? book.getPublishDate().getYear() : "Date inconnue"));
        detailsLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #FFFFFF;");

        infoBox.getChildren().addAll(titleLabel, authorLabel, detailsLabel);

        infoBox.setOnMousePressed(e -> openBookDetail(book));
        infoBox.setCursor(Cursor.HAND);
        // Contrôles (status et favoris)
        VBox controlsBox = new VBox(10);
        controlsBox.setAlignment(Pos.TOP_RIGHT);

        // Status du livre
        ComboBox<ReadingStatus> statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll(ReadingStatus.TO_READ, ReadingStatus.IN_PROGRESS,
                ReadingStatus.FINISHED, ReadingStatus.ABANDONED);

        // Récupérer le statut actuel du livre
        UserBook userBook = dataAccessFacade.findUserBookByID(book.getIsbn()).orElse(null);
        ReadingStatus currentStatus = userBook != null ?
                dataAccessFacade.get_status(book.getIsbn()) : ReadingStatus.TO_READ;
        statusComboBox.setValue(currentStatus);

        // Checkbox favoris
        CheckBox favoriteCheck = new CheckBox("Favoris");
        favoriteCheck.setSelected(userBook != null && userBook.isFavorite());

        // Événements
        statusComboBox.setOnAction(e -> updateBookStatus(book, statusComboBox.getValue()));
        favoriteCheck.setOnAction(e -> updateBookFavorite(book, favoriteCheck.isSelected()));

        controlsBox.getChildren().addAll(statusComboBox, favoriteCheck);

        // Ajouter tous les éléments au conteneur principal
        bookPane.getChildren().addAll(coverView, infoBox, controlsBox);

        return bookPane;
    }

    /**
     * Met à jour les contrôles de pagination
     */
    private void updatePaginationControls() {
        int totalBooks = filteredBooks.size();
        int totalPages = (int) Math.ceil((double) totalBooks / BOOKS_PER_PAGE);

        // Mettre à jour le texte d'information de page
        if (totalBooks == 0) {
            view.updatePaginationInfo("Aucun livre trouvé");
        } else {
            int startIndex = currentPage * BOOKS_PER_PAGE + 1;
            int endIndex = Math.min((currentPage + 1) * BOOKS_PER_PAGE, totalBooks);
            view.updatePaginationInfo(String.format("Affichage %d-%d sur %d livres",
                    startIndex, endIndex, totalBooks));
        }

        // Activer/désactiver les boutons de navigation
        view.setPreviousButtonDisabled(currentPage == 0);
        view.setNextButtonDisabled(currentPage >= totalPages - 1 || totalBooks == 0);
    }

    /**
     * Navigue vers la page précédente
     */
    private void navigateToPreviousPage() {
        if (currentPage > 0) {
            currentPage--;
            displayBooksInCenter();
        }
    }

    /**
     * Navigue vers la page suivante
     */
    private void navigateToNextPage() {
        int totalBooks = filteredBooks.size();
        int totalPages = (int) Math.ceil((double) totalBooks / BOOKS_PER_PAGE);

        if (currentPage < totalPages - 1) {
            currentPage++;
            displayBooksInCenter();
        }
    }

    /**
     * Réinitialise la pagination
     */
    private void resetPagination() {
        currentPage = 0;
        displayBooksInCenter();
    }

    /**
     * Applique un filtre par statut
     */
    private void applyStatusFilter(ReadingStatus status) {
        if (status == null) {
            filteredBooks.setPredicate(book -> true);
        } else {
            filteredBooks.setPredicate(book -> {
                UserBook userBook = dataAccessFacade.findUserBookByID(book.getIsbn()).orElse(null);
                return userBook != null && dataAccessFacade.get_status(book.getIsbn()) == status;
            });
        }
    }

    /**
     * Applique un filtre pour les favoris
     */
    private void applyFavoriteFilter() {
        filteredBooks.setPredicate(book -> {
            UserBook userBook = dataAccessFacade.findUserBookByID(book.getIsbn()).orElse(null);
            return userBook != null && userBook.isFavorite();
        });
    }

    /**
     * Applique un filtre de recherche
     */
    private void applySearchFilter() {
        String filterType = view.getSelectedFilterType();
        String searchText = view.getSearchText().trim().toLowerCase();

        if (searchText.isEmpty()) {
            filteredBooks.setPredicate(book -> true);
        } else {
            switch (filterType) {
                case "ISBN":
                    filteredBooks.setPredicate(book ->
                            String.valueOf(book.getIsbn()).contains(searchText));
                    break;
                case "Titre":
                    filteredBooks.setPredicate(book ->
                            book.getTitle().toLowerCase().contains(searchText));
                    break;
                case "Auteur":
                    filteredBooks.setPredicate(book ->
                            book.getAuthor().toLowerCase().contains(searchText));
                    break;
                default:
                    filteredBooks.setPredicate(book -> true);
            }
        }
    }

    /**
     * Met à jour le statut d'un livre
     */
    private void updateBookStatus(Book book, ReadingStatus newStatus) {
        if (dataAccessFacade.updateStatus(book.getIsbn(), newStatus)) {
            // Rafraîchir les données
            loadBooks();

            // Stocker le prédicat actuel
            Predicate<? super Book> oldPredicate = filteredBooks.getPredicate();

            // Réinitialiser puis réappliquer le même prédicat
            filteredBooks.setPredicate(null);
            filteredBooks.setPredicate(oldPredicate);

            // Rafraîchir l'affichage
            displayBooksInCenter();
        } else {
            view.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de mettre à jour le statut du livre.");
        }
    }

    /**
     * Met à jour le statut favori d'un livre
     */
    private void updateBookFavorite(Book book, boolean isFavorite) {
        if (dataAccessFacade.updateFavorite(isFavorite ? 1 : 0, book.getIsbn())) {
            // Rafraîchir les données
            loadBooks();

            // Stocker le prédicat actuel
            Predicate<? super Book> oldPredicate = filteredBooks.getPredicate();

            // Réinitialiser puis réappliquer le même prédicat
            filteredBooks.setPredicate(null);
            filteredBooks.setPredicate(oldPredicate);

            // Rafraîchir l'affichage
            displayBooksInCenter();
        } else {
            view.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible de mettre à jour le statut favori du livre.");
        }
    }

    /**
     * Met à jour les recommandations de livres
     */

    private void updateRecommendations() {
        CompletableFuture.runAsync(this::fetchRecommendationsAsync)
                .exceptionally(this::handleRecommendationError);
    }

    private Void fetchRecommendationsAsync() {
        try {
            List<Book> allBooks = dataAccessFacade.findAllBooks();
            logBooks(allBooks);

            List<Book> userBooks = dataAccessFacade.findAllUserBooks();
            List<Book> availableBooks = filterAvailableBooks(allBooks, userBooks);

            recommendedBooks = selectRandomBooks(availableBooks, 3);

            Platform.runLater(this::displayRecommendations);
        } catch (Exception e) {
            throw new CompletionException(e);
        }
        return null;
    }

    private void logBooks(List<Book> books) {
        System.out.println("-".repeat(100));
        books.forEach(b -> System.out.println(b.getIsbn() + " : " + b.getTitle()));
        System.out.println("-".repeat(100));
    }

    private List<Book> filterAvailableBooks(List<Book> allBooks, List<Book> userBooks) {
        return allBooks.stream()
                .filter(book -> !isBookOwnedByUser(book, userBooks))
                .collect(Collectors.toList());
    }

    private boolean isBookOwnedByUser(Book book, List<Book> userBooks) {
        return userBooks.stream()
                .anyMatch(userBook -> userBook.getIsbn() == book.getIsbn());
    }

    private List<Book> selectRandomBooks(List<Book> availableBooks, int count) {
        List<Book> selected = new ArrayList<>();

        if (availableBooks.size() <= count) {
            return new ArrayList<>(availableBooks);
        }

        Random random = new Random();
        List<Book> availableCopy = new ArrayList<>(availableBooks);

        while (selected.size() < count && !availableCopy.isEmpty()) {
            int index = random.nextInt(availableCopy.size());
            selected.add(availableCopy.remove(index));
        }

        return selected;
    }

    private Void handleRecommendationError(Throwable e) {
        e.printStackTrace();
        Platform.runLater(() ->
                view.showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Erreur lors de la récupération des recommandations: " + e.getMessage())
        );
        return null;
    }

    /**
     * Affiche les recommandations
     */
    private void displayRecommendations() {
        List<HBox> recommendationPanes = new ArrayList<>();

        if (recommendedBooks.isEmpty()) {
            Label noRecommendationsLabel = new Label("Aucune recommandation disponible.");
            noRecommendationsLabel.setStyle("-fx-text-fill:#FFFFFF");
            HBox emptyPane = new HBox(noRecommendationsLabel);
            emptyPane.setAlignment(Pos.CENTER);
            recommendationPanes.add(emptyPane);
        } else {
            // Ajouter chaque livre recommandé
            for (Book book : recommendedBooks) {
                HBox recommendationPane = createRecommendationPane(book);
                recommendationPanes.add(recommendationPane);
            }
        }

        view.updateRecommendations(recommendationPanes);
    }

    /**
     * Crée un panneau pour afficher une recommandation
     */
    private HBox createRecommendationPane(Book book) {
        // Conteneur principal
        HBox bookPane = new HBox(10);
        bookPane.setPadding(new Insets(8));
        bookPane.setAlignment(Pos.CENTER_LEFT);
        bookPane.setStyle("-fx-border-color: #2E3A4A;-fx-border-radius: 5; -fx-background-color: #1E293A;");

        // Image de couverture
        ImageView coverView = new ImageView();
        try {
            Image coverImage = new Image(book.getImage(), true);
            coverView.setImage(coverImage);
        } catch (Exception e) {
            // Image par défaut si erreur
        }
        coverView.setFitWidth(60);
        coverView.setFitHeight(90);
        coverView.setPreserveRatio(true);

        // Informations du livre
        VBox infoBox = new VBox(3);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        Label titleLabel = new Label(book.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        titleLabel.setWrapText(true);

        Label authorLabel = new Label("par " + book.getAuthor());
        authorLabel.setStyle("-fx-font-size: 11;");

        Button addButton = new Button("Ajouter");
        addButton.setOnAction(e -> addBookToLibrary(book));

        infoBox.getChildren().addAll(titleLabel, authorLabel, addButton);

        // Ajouter les éléments au conteneur principal
        bookPane.getChildren().addAll(coverView, infoBox);

        return bookPane;
    }

    /**
     * Ajoute un livre à la bibliothèque de l'utilisateur
     */
    private void addBookToLibrary(Book book) {
        try {
            // Créer un nouvel objet UserBook
            // Utiliser l'ID utilisateur 1 par défaut si nous ne pouvons pas le récupérer
            UserBook userBook = new UserBook(book.getIsbn(), UserManager.getUserId());

            // Ajouter le livre à la bibliothèque de l'utilisateur
            boolean success = dataAccessFacade.saveUserBook(userBook);

            if (success) {
                view.showAlert(Alert.AlertType.INFORMATION, "Succès",
                        "Livre ajouté à votre bibliothèque !");

                // Actualiser la liste des livres et les recommandations
                loadBooks();
                displayBooksInCenter();
                updateRecommendations();
            } else {
                view.showAlert(Alert.AlertType.ERROR, "Erreur",
                        "Impossible d'ajouter le livre à votre bibliothèque.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            view.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Une erreur est survenue: " + e.getMessage());
        }
    }

    /**
     * Ouvre la vue de connexion
     */
    private void openLoginView() {
        Stage loginStage = new Stage();
        LoginView loginView = new LoginView(loginStage);
        LoginPresenter loginPresenter = new LoginPresenter(loginView, dataAccessFacade, loginStage);

        // Fermer la fenêtre principale
        view.getStage().close();
    }

    /**
     * Ouvre la vue du scanner
     */
    private void openScannerView() {
        Stage scannerStage = new Stage();
        ScannerView scannerView = new ScannerView(scannerStage);
        // Passage de la référence this (MainPresenter) au ScannerPresenter
        ScannerPresenter scannerPresenter = new ScannerPresenter(scannerView, dataAccessFacade, this);

        // Lorsque la vue du scanner se ferme, actualiser les livres
        scannerStage.setOnHidden(e -> {
            loadBooks();
            displayBooksInCenter();
        });
    }

    /**
     * Gère le scan d'un livre dans la vue principale (non-bloquant)
     * Cette méthode est appelée par ScannerPresenter quand l'utilisateur choisit OCR
     *
     * @param selectedFile Fichier image à scanner
     */
    public void handleScanInMainView(File selectedFile) {
        ScannerService scannerService = initScanService();
        setupProgressView(scannerService);
        configureEventListeners(scannerService);
        startScan(scannerService, selectedFile);
    }

    private ScannerService initScanService() {
        return new ScannerService();
    }

    private void setupProgressView(ScannerService scannerService) {
        scanProgressView.setCancelAction(() -> {
            scannerService.cancelScan();
            scanProgressView.hideProgress();
        });
        scanProgressView.showProgress();
    }

    private void configureEventListeners(ScannerService scannerService) {
        scannerService.addPropertyChangeListener(evt -> {
            String propertyName = evt.getPropertyName();
            Object newValue = evt.getNewValue();

            switch (propertyName) {
                case ScannerService.SCAN_STARTED:
                    handleScanStarted();
                    break;
                case ScannerService.SCAN_STATUS:
                    handleScanStatus((String) newValue);
                    break;
                case ScannerService.SCAN_COMPLETED:
                    handleScanCompleted((ScanResult) newValue);
                    break;
                case ScannerService.SCAN_ERROR:
                    handleScanError((String) newValue);
                    break;
            }
        });
    }

    private void handleScanStarted() {
        Platform.runLater(() -> scanProgressView.updateStatus("Scan démarré..."));
    }

    private void handleScanStatus(String status) {
        Platform.runLater(() -> scanProgressView.updateStatus(status));
    }

    private void handleScanCompleted(ScanResult result) {
        Platform.runLater(() -> {
            scanProgressView.updateStatus("Livre trouvé : " + result.getTitle());
            processScanResultInMainView(result);
            scheduleProgressHiding();
        });
    }

    private void scheduleProgressHiding() {
        CompletableFuture.runAsync(() -> Platform.runLater(() -> scanProgressView.hideProgress()));
    }

    private void handleScanError(String errorMessage) {
        Platform.runLater(() -> {
            scanProgressView.updateStatus("Erreur : " + errorMessage);
            view.showAlert(Alert.AlertType.ERROR, "Erreur de scan", errorMessage);
            scanProgressView.hideProgress();
        });
    }

    private void startScan(ScannerService scannerService, File selectedFile) {
        scannerService.scan(selectedFile);
    }

    /**
     * Traite le résultat du scan et ajoute le livre à la bibliothèque
     * Cette méthode est utilisée uniquement par le scan non-bloquant
     */
    private void processScanResultInMainView(ScanResult result) {
        try {
            if (result.isSuccess()) {
                long isbn = Long.parseLong(result.getIsbn());

                Book book = new Book(isbn, result.getAuthor(), result.getTitle(), "", result.getCoverUrl(),
                        result.getPages(), "", LocalDate.of(result.getYear(), 1, 1),
                        LocalDate.now()
                );

                // Sauvegarder le livre dans la base de données générale
                dataAccessFacade.saveBook(book);

                // Ajouter le livre à la bibliothèque de l'utilisateur
                UserBook userBook = new UserBook(isbn, UserManager.getUserId());
                dataAccessFacade.saveUserBook(userBook);

                // Mettre à jour l'affichage des livres
                loadBooks();
                displayBooksInCenter();

                view.showAlert(Alert.AlertType.INFORMATION, "Succès",
                        "Livre ajouté avec succès : " + result.getTitle());
            } else {
                view.showAlert(Alert.AlertType.ERROR, "Échec du scan", result.getErrorMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            view.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de l'ajout du livre : " + e.getMessage());
        }
    }

    /**
     * Ouvre la vue d'importation CSV
     */
    private void openImporterView() {
        try {
            // Charger le FXML de la vue d'importation CSV
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/csv_import_view.fxml"));
            Parent root = loader.load();
            // Obtenir le contrôleur FXML (presenter)
            CsvImportPresenter presenter = loader.getController();
            // Créer un nouveau Stage pour la fenêtre modale
            Stage importStage = new Stage();
            importStage.setTitle("Importation de livres CSV");
            importStage.setScene(new Scene(root));
            importStage.initModality(Modality.WINDOW_MODAL);
            importStage.initOwner(view.getStage());
            importStage.setResizable(false);
            // Obtenir l'ID utilisateur (utiliser 1 par défaut)
            int userId = UserManager.getUserId();
            // Initialiser le presenter avec les dépendances nécessaires
            presenter.initialize(importStage, dataAccessFacade, userId);
            // Configurer la fermeture de la fenêtre pour libérer les ressources
            importStage.setOnCloseRequest(event -> presenter.shutdown());
            // Ajouter un event handler pour actualiser les livres lorsque la fenêtre se ferme
            importStage.setOnHidden(e -> {
                loadBooks();
                displayBooksInCenter();
            });
            // Afficher la fenêtre d'importation
            importStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            view.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir la fenêtre d'importation: " + e.getMessage());
        }
    }

    /**
     * Génère les statistiques de lecture
     */
    private void generateStatistics() {
        try {
            StatisticsUtil statisticsUtil = new StatisticsUtil();
            // Générer les statistiques (utilisation de la classe StatisticsUtil sans paramètre)
            statisticsUtil.generateStatistics(dataAccessFacade);

        } catch (Exception e) {
            e.printStackTrace();
            view.showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de la génération des statistiques: " + e.getMessage());
        }
    }

    private void openBookDetail(Book book){
        BookDetailView bookDetailView = new BookDetailView(view.getStage());
        BookDetailPresenter bookDetailPresenter = new BookDetailPresenter(bookDetailView,dataAccessFacade,view.getStage(),book);
    }


}