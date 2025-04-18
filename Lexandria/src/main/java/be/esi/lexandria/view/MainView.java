package be.esi.lexandria.view;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

/**
 * Vue principale de l'application, responsable uniquement de l'affichage
 * Toute la logique métier est dans le MainPresenter
 */
public class MainView {
    private final Stage stage;

    // Composants FXML (référencés depuis le Presenter)
    private BorderPane mainPane;
    private VBox leftPane;
    private VBox rightPane;
    private BorderPane centerPane;
    private HBox topPane;

    // Filtres
    private Button allBooksButton;
    private Button toReadButton;
    private Button inProgressButton;
    private Button finishedButton;
    private Button abandonedButton;
    private Button favoriteButton;

    // Recherche
    private ComboBox<String> filterComboBox;
    private TextField searchField;
    private Button searchButton;

    // Actions
    private Button scanButton;
    private Button importButton;
    private Button statsButton;
    private Button logoutButton;

    // Affichage des livres
    private ScrollPane booksScrollPane;
    private VBox booksListView;

    // Pagination
    private Button previousButton;
    private Button nextButton;
    private Label pageInfoLabel;

    // Recommandations
    private Button refreshButton;
    private ScrollPane recommendationsScrollPane;
    private VBox recommendationsBox;

    /**
     * Constructeur de la vue principale
     * @param stage Stage à utiliser pour cette vue
     */
    public MainView(Stage stage) {
        this.stage = stage;
    }

    /**
     * Définit les références aux composants UI depuis le Presenter
     */
    public void setUIControls(BorderPane mainPane, VBox leftPane, VBox rightPane, BorderPane centerPane, HBox topPane,
                              Button allBooksButton, Button toReadButton, Button inProgressButton, Button finishedButton,
                              Button abandonedButton, Button favoriteButton, ComboBox<String> filterComboBox,
                              TextField searchField, Button searchButton, Button scanButton, Button importButton,
                              Button statsButton, Button logoutButton, ScrollPane booksScrollPane, VBox booksListView,
                              Button previousButton, Button nextButton, Label pageInfoLabel, Button refreshButton,
                              ScrollPane recommendationsScrollPane, VBox recommendationsBox) {
        this.mainPane = mainPane;
        this.leftPane = leftPane;
        this.rightPane = rightPane;
        this.centerPane = centerPane;
        this.topPane = topPane;
        this.allBooksButton = allBooksButton;
        this.toReadButton = toReadButton;
        this.inProgressButton = inProgressButton;
        this.finishedButton = finishedButton;
        this.abandonedButton = abandonedButton;
        this.favoriteButton = favoriteButton;
        this.filterComboBox = filterComboBox;
        this.searchField = searchField;
        this.searchButton = searchButton;
        this.scanButton = scanButton;
        this.importButton = importButton;
        this.statsButton = statsButton;
        this.logoutButton = logoutButton;
        this.booksScrollPane = booksScrollPane;
        this.booksListView = booksListView;
        this.previousButton = previousButton;
        this.nextButton = nextButton;
        this.pageInfoLabel = pageInfoLabel;
        this.refreshButton = refreshButton;
        this.recommendationsScrollPane = recommendationsScrollPane;
        this.recommendationsBox = recommendationsBox;
    }

    /**
     * Affiche la scène sur le stage
     */
    public void show(Scene scene) {
        stage.setTitle("Lexandria - Votre bibliothèque personnelle");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Récupère le texte de recherche
     */
    public String getSearchText() {
        return searchField.getText();
    }

    /**
     * Récupère le type de filtre sélectionné
     */
    public String getSelectedFilterType() {
        return filterComboBox.getValue();
    }

    /**
     * Initialise la ComboBox de filtre
     */
    public void initializeFilterComboBox(List<String> filterTypes) {
        filterComboBox.getItems().addAll(filterTypes);
        filterComboBox.getSelectionModel().selectFirst();
    }

    /**
     * Met à jour la liste des livres affichés
     */
    public void updateBooksList(List<HBox> bookPanes) {
        booksListView.getChildren().clear();
        booksListView.getChildren().addAll(bookPanes);
    }

    /**
     * Met à jour les recommandations
     */
    public void updateRecommendations(List<HBox> recommendationPanes) {
        recommendationsBox.getChildren().clear();
        recommendationsBox.getChildren().addAll(recommendationPanes);
    }

    /**
     * Met à jour l'information de pagination
     */
    public void updatePaginationInfo(String info) {
        pageInfoLabel.setText(info);
    }

    /**
     * Active/désactive les boutons de pagination
     */
    public void setPreviousButtonDisabled(boolean disabled) {
        previousButton.setDisable(disabled);
    }

    public void setNextButtonDisabled(boolean disabled) {
        nextButton.setDisable(disabled);
    }

    /**
     * Affiche une alerte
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
     * Renvoie le stage de cette vue
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Donne accès au conteneur parent HBox topPane pour l'affichage du scan
     */
    public HBox getTopPane() {
        return topPane;
    }
}