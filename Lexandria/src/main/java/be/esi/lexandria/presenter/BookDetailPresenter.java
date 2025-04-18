package be.esi.lexandria.presenter;

import be.esi.lexandria.model.DataAccessFacade;
import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.ReadingStatus;
import be.esi.lexandria.view.BookDetailView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

import static javafx.stage.Modality.WINDOW_MODAL;


public class BookDetailPresenter {

    @FXML
    private ImageView couverture;

    @FXML
    private Label title;

    @FXML
    private Label summary;

    @FXML
    private Label author;


    @FXML
    private HBox booksContainer;
    @FXML
    private Label publisher;

    @FXML
    private Label total_pages;

    @FXML
    private Label suggestions;

    @FXML
    private Label statut;

    private long isbn = 9658742365L;

    private BookDetailView detailView;

    private Book bookdetail;

    private final DataAccessFacade dataAccessFacade;

    private Stage detailStage;

    public BookDetailPresenter(BookDetailView view, DataAccessFacade dataAccessFacade, Stage stage) {

        this.dataAccessFacade = dataAccessFacade;
        dataAccessFacade.login("jashan", "jadoredevops");
        title = new Label();
        couverture = new ImageView();
        summary = new Label();
        author = new Label();
        publisher = new Label();
        total_pages = new Label();
        suggestions = new Label();
        booksContainer = new HBox();
        this.statut = new Label();
        this.detailStage = stage;
        this.detailView = view;
        loadFXML();

    }


    private void loadFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/detailpage.fxml"));
            loader.setController(this);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1500, 700);
            detailView.setUiControls(couverture, title, summary, author, booksContainer, publisher, total_pages, suggestions, statut);
            detailView.show(scene);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement  de la vue de connexion: " + e.getMessage());
        }
    }


    @FXML
    private void initialize() {
        bookdetail = dataAccessFacade.findUserBookbyISBN(isbn);
        title.setText(bookdetail.title());
        couverture.setImage(new Image(bookdetail.image()));
        summary.setText(bookdetail.summary());
        author.setText("Auteur : " + bookdetail.author());
        publisher.setText("Maison d'édition : " + bookdetail.publishers());
        total_pages.setText("Nombre de pages : " + bookdetail.nbPages());
        suggestions.setText("l'auteur de " + bookdetail.title() + " a aussi écrit");
        String status_message = convertingEnum(dataAccessFacade.get_statut(isbn));
        statut.setText("Statut : " + status_message);
        loadSuggestedBooks();
    }


    private String convertingEnum(ReadingStatus readingStatus) {
        switch (readingStatus) {
            case TO_READ:
                return "À lire";
            case ABANDONED:
                return "Abandonné";

            case FINISHED:
                return "Terminé";
            case IN_PROGRESS:
                return "En cours";
            default:
                return "Non défini";
        }
    }

    private void loadSuggestedBooks() {
        booksContainer.getChildren().clear();

        List<Book> authorBooks = dataAccessFacade.findBookByAuthor(bookdetail.author());

        authorBooks.removeIf(book -> book.isbn() == isbn);
        if (authorBooks.isEmpty()) {
            VBox emptyMessage = createEmptyState();
            booksContainer.getChildren().add(emptyMessage);
            return;
        }
        int maxBooks = Math.min(authorBooks.size(), 6);

        // Créer les éléments visuels pour chaque livre
        for (int i = 0; i < maxBooks; i++) {
            Book book = authorBooks.get(i);
            VBox bookBox = createBookBox(book, i + 1);

            detailView.addBookToContainer(bookBox);
        }
    }

    private VBox createBookBox(Book book, int index) {
        VBox bookBox = new VBox();
        bookBox.setAlignment(Pos.CENTER);
        bookBox.setPrefHeight(150.0);
        bookBox.setPrefWidth(120.0);
        bookBox.setStyle("-fx-background-color: #364155; -fx-background-radius: 8; -fx-padding: 5 5 5 5;");
        bookBox.setPadding(new Insets(10, 10, 10, 10));


        ImageView coverImage = new ImageView();
        coverImage.setFitHeight(100.0);
        coverImage.setFitWidth(90.0);
        coverImage.setPickOnBounds(true);
        coverImage.setPreserveRatio(true);
        coverImage.setStyle("-fx-cursor: hand;");

        //todo : une image par défaut si aucune couverture
        String imageUrl = book.image();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            coverImage.setImage(new Image(imageUrl));
        } else {
            coverImage.setImage(new Image("@book" + index + ".png"));
        }

        DropShadow shadow = new DropShadow();
        shadow.setHeight(8.0);
        shadow.setRadius(3.5);
        shadow.setWidth(8.0);
        shadow.setColor(Color.color(0, 0, 0, 0.3));
        coverImage.setEffect(shadow);

        Label titleLabel = new Label(book.title());
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setFont(Font.font("Segoe UI Semibold", 14.0));
        VBox.setMargin(titleLabel, new Insets(8, 0, 0, 0));

        DropShadow boxShadow = new DropShadow();
        boxShadow.setHeight(10.0);
        boxShadow.setRadius(4.5);
        boxShadow.setWidth(10.0);
        boxShadow.setColor(Color.color(0, 0, 0, 0.3));
        bookBox.setEffect(boxShadow);

        bookBox.getChildren().addAll(coverImage, titleLabel);

        return bookBox;
    }


    private VBox createEmptyState() {
        VBox messageBox = new VBox();
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setPrefHeight(150.0);
        messageBox.setPrefWidth(570.0);
        messageBox.setStyle("-fx-background-color: #364155; -fx-background-radius: 12; -fx-padding: 20;");

        Label mainMessage = new Label("Aucune autre œuvre disponible");
        mainMessage.setTextFill(Color.WHITE);
        mainMessage.setFont(Font.font("Segoe UI Bold", 18.0));  // Taille légèrement réduite
        VBox.setMargin(mainMessage, new Insets(0, 0, 10, 0));  // Marge réduite

        Line decorLine = new javafx.scene.shape.Line();
        decorLine.setStartX(0);
        decorLine.setEndX(180);
        decorLine.setStroke(Color.web("#4A7AB8"));
        decorLine.setStrokeWidth(2);
        VBox.setMargin(decorLine, new Insets(0, 0, 10, 0));  // Marge réduite

        Label subMessage = new Label("Cet auteur n'a pas d'autres livres dans notre collection pour le moment");
        subMessage.setTextFill(Color.web("#D0D0D0"));
        subMessage.setFont(Font.font("Segoe UI", 14.0));  // Taille légèrement réduite
        subMessage.setWrapText(true);
        subMessage.setTextAlignment(TextAlignment.CENTER);

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.color(0, 0, 0, 0.25));
        shadow.setRadius(8);
        messageBox.setEffect(shadow);

        messageBox.getChildren().addAll(mainMessage, decorLine, subMessage);

        return messageBox;
    }


    @FXML
    private void showUpdateStatusModal() {
        Stage modalStage = new Stage();
        modalStage.setTitle("Modifier le statut de lecture");
        modalStage.initOwner(detailStage);
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Sélectionnez un nouveau statut");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));

        ComboBox<ReadingStatus> statusComboBox = new ComboBox<>();
        stylingComboBox(statusComboBox);


        Button confirmButton = new Button("Mettre à jour");
        confirmButton.setStyle("-fx-background-color: #4A7AB8; -fx-text-fill: white;");
        Label errorLabel = new Label("Erreur lors de la mise à jour du statut");

        confirmButton.setOnAction(e -> {
            ReadingStatus selectedStatus = statusComboBox.getValue();

            if (selectedStatus != null) {
                boolean updated = dataAccessFacade.updateStatut(isbn, selectedStatus);
                if (updated) {
                    errorLabel.setVisible(false);
                    detailView.setStatut(convertingEnum(selectedStatus));
                    modalStage.close();
                } else {
                    errorLabel.setStyle("-fx-text-fill: white;");
                    errorLabel.setVisible(true);

                    System.err.println("Échec de mise à jour du statut.");
                }

            }
        });

        VBox layout = new VBox(15);
        stylingLayout(layout);
        layout.getChildren().addAll(errorLabel, header, statusComboBox, confirmButton);


        Scene modalScene = new Scene(layout, 320, 200);
        modalStage.setScene(modalScene);

        modalStage.showAndWait();
    }


    private void stylingLayout(VBox layout) {
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color:  #1E2A3A; ");
        layout.setAlignment(Pos.CENTER);


    }

    private void stylingComboBox(ComboBox<ReadingStatus> statusComboBox) {
        statusComboBox.setStyle(
                "-fx-font-size: 13px; " +
                "-fx-border-color: #3D5A80; " +
                "-fx-border-width: 1px; " +
                "-fx-border-radius: 3px;"
        );
        statusComboBox.getItems().addAll(ReadingStatus.values());
        statusComboBox.setValue(dataAccessFacade.get_statut(isbn));
        statusComboBox.setPrefWidth(250);
    }


    @FXML
    private void showUpDeleteBookModal() {
        Stage modalStage = new Stage();
        modalStage.setTitle("Suppression d'un livre");
        modalStage.initOwner(detailStage);
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Êtes-vous sûr de vouloir supprimer " + bookdetail.title() + " de votre bibliothéque ?");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));


        HBox hbox = new HBox(15);
        hbox.setAlignment(Pos.CENTER);

        Button oui = new Button("Oui");
        Button non = new Button("Non");

        String buttonStyle = "-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;";

        oui.setStyle(buttonStyle);
        non.setStyle(buttonStyle);

        oui.setOnAction(e -> {
            boolean isDeleted = dataAccessFacade.delete_book_from_user_library(isbn);
            //todo : Une fonction permettant de retourner à la page précédente (ou) menu principale
        });


        non.setOnAction(e -> {
            modalStage.close();

        });
        hbox.getChildren().addAll(non, oui);

        VBox layout = new VBox(15);
        stylingLayout(layout);

        layout.getChildren().addAll(header, hbox);

        Scene modalScene = new Scene(layout, 620, 200);
        modalStage.setScene(modalScene);
        modalStage.showAndWait();
    }


}
