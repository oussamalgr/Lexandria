package be.esi.lexandria.presenter;

import be.esi.lexandria.model.DataAccessFacade;
import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Comment;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.ReadingStatus;
import be.esi.lexandria.view.BookDetailView;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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

    @FXML
    private TextArea commentField;

    @FXML
    private Label secondTitle;

    @FXML
    private VBox commentView;

    private long isbn;

    private BookDetailView detailView;

    private List<Comment> commentList;

    private List<Book> authorBooks;
    private Book bookdetail;

    private final DataAccessFacade dataAccessFacade;
    private ExecutorService imageLoadExecutor;
    private ExecutorService executor;


    private Stage detailStage;

    private static final String DEFAULT_COVER = BookDetailPresenter.class.getResource("/be/esi/lexandria/lexandria/default_image/book-cover-unavailable.png").toString();
    private final int BOOKS_PER_PAGE = 6;

    //todo : peut être recevoir le livre directement pour travailler dessus
    public BookDetailPresenter(BookDetailView view, DataAccessFacade dataAccessFacade, Stage stage, long isbn) {
        this.detailView = view;
        this.dataAccessFacade = dataAccessFacade;
        dataAccessFacade.login("jashan", "jadoredevops");
        this.detailStage = stage;
        this.isbn = isbn;
        loadFXML();

    }


    private void loadFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/detailpage.fxml"));

            loader.setController(this);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1500, 700);
            detailView.setUiControls(couverture, title, summary, author, booksContainer, publisher, total_pages, suggestions, statut, commentView);
            detailView.show(scene);
            executor = Executors.newSingleThreadExecutor();
            imageLoadExecutor = Executors.newFixedThreadPool(3);
            loadDataAsync();
            detailStage.setOnCloseRequest(event -> cleanup());

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement  de la vue de connexion: " + e.getMessage());
        }
    }


    /**
     * Initializes and populates the UI components with book details retrieved from the data access layer.
     */
    private void loadDataAsync() {
        final long bookIsbn = this.isbn;

        // Charger le livre et déclencher les autres opérations
        CompletableFuture.supplyAsync(() -> {
                    try {
                        return dataAccessFacade.findUserBookbyISBN(bookIsbn);
                    } catch (Exception e) {
                        Platform.runLater(() ->
                                detailView.showAlert(Alert.AlertType.ERROR, "Erreur",
                                        "Impossible de charger les détails: " + e.getMessage()));
                        throw new CompletionException(e);
                    }
                }, executor)
                .thenAccept(book -> {
                    // Stocker et afficher les détails du livre
                    bookdetail = book;
                    Platform.runLater(() -> updateBookDetails(book));

                    CompletableFuture.runAsync(() -> {
                        loadBookStatus(bookIsbn);
                        loadAuthorBooks(book.author());
                        loadComments();

                    }, executor);


                });

    }


    private void updateBookDetails(Book book) {
        try {
            title.setText(book.title());
            secondTitle.setText("Titre : " + book.title());
            summary.setText(book.summary() == null ?
                    "Cet ouvrage n'a pas de résumé disponible pour le moment." :
                    book.summary());
            author.setText(book.author() == null ?
                    "Auteur inconnu" :
                    "Auteur : " + book.author());
            publisher.setText(book.publishers() == null ?
                    "Maison d'édition : ?" :
                    "Maison d'édition : " + book.publishers());
            total_pages.setText(book.nbPages() == 0 ?
                    "Nombre de pages : ?" :
                    "Nombre de pages : " + book.nbPages());

            String imageUrl = book.image() == null ? DEFAULT_COVER : book.image();
            loadImageAsync(couverture, imageUrl);
        } catch (Exception e) {
            System.err.println("Erreur lors de la mise à jour de l'interface: " + e.getMessage());
        }
    }

    private void loadBookStatus(long isbn) {
        try {
            ReadingStatus status = dataAccessFacade.get_statut(isbn);
            final String statusMessage = convertingEnum(status);
            Platform.runLater(() -> statut.setText("Statut : " + statusMessage));
        } catch (Exception e) {
            System.err.println(": " + e.getMessage());
            detailView.showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement du statut");

        }
    }

    private void loadAuthorBooks(String authorName) {
        try {
            List<Book> books = dataAccessFacade.findBookByAuthor(authorName);
            authorBooks = new ArrayList<>(books);
            authorBooks.removeIf(b -> b.isbn() == isbn);

            // Précharger les images
            preloadImages(authorBooks);

            Platform.runLater(() -> {
                suggestions.setText("L'auteur de " + bookdetail.title() + " a aussi écrit");
                initSuggestedBooks();
            });
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des livres de l'auteur: " + e.getMessage());
            detailView.showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargements des livres de l'auteur");
        }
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


    private void initSuggestedBooks() {

        booksContainer.getChildren().clear();
        authorBooks.removeIf(book -> book.isbn() == isbn);

        if (authorBooks.isEmpty()) {
            VBox emptyMessage = createEmptyState();
            detailView.addBookToContainer(emptyMessage);
            return;
        }

        int booksToShow = Math.min(authorBooks.size(), BOOKS_PER_PAGE);
        // Créer les éléments visuels pour chaque livre
        for (int i = 0; i < booksToShow; i++) {
            Book book = authorBooks.get(i);
            VBox bookBox = createBookBox(book);
            detailView.addBookToContainer(bookBox);
        }

        // Ajouter le bouton de rafraîchissement aléatoire seulement si nous avons plus de livres que BOOKS_PER_PAGE
        if (authorBooks.size() > BOOKS_PER_PAGE) {
            VBox randomButton = createRandomRefreshButton();
            detailView.addBookToContainer(randomButton);
        }
    }

    private void randomRefreshBooks() {
        // Lancer le traitement en arrière-plan sans bloquer l'UI
        executor.submit(() -> {
            // Créer une copie de la liste et la mélanger en arrière-plan
            List<Book> shuffledBooks = new ArrayList<>(authorBooks);
            Collections.shuffle(shuffledBooks);

            // Préparer les éléments UI en arrière-plan
            List<VBox> newBookBoxes = new ArrayList<>();
            int booksToShow = Math.min(shuffledBooks.size(), BOOKS_PER_PAGE);

            for (int i = 0; i < booksToShow; i++) {
                final Book book = shuffledBooks.get(i);
                // Créer les boîtes pour chaque livre en arrière-plan
                final VBox bookBox = createBookBox(book);
                newBookBoxes.add(bookBox);
            }

            // Ajouter le bouton de rafraîchissement si nécessaire
            final VBox refreshButton = shuffledBooks.size() > BOOKS_PER_PAGE ?
                    createRandomRefreshButton() : null;

            // Mettre à jour l'UI sur le thread JavaFX
            Platform.runLater(() -> updateUIWithNewBooks(shuffledBooks, newBookBoxes, refreshButton));
        });
    }

    private void updateUIWithNewBooks(List<Book> shuffledBooks, List<VBox> newBookBoxes, VBox refreshButton) {
        // Mettre à jour la liste d'origine
        authorBooks.clear();
        authorBooks.addAll(shuffledBooks);

        // Mettre à jour l'UI avec les éléments déjà créés
        booksContainer.getChildren().clear();

        // Ajouter les boîtes de livres
        for (VBox box : newBookBoxes) {
            detailView.addBookToContainer(box);
        }

        // Ajouter le bouton si nécessaire
        if (refreshButton != null) {
            detailView.addBookToContainer(refreshButton);
        }
    }

    private VBox createBookBox(Book book) {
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
        loadImageAsync(coverImage, book.image());
        coverImage.setOnMouseClicked(e -> {
            if (dataAccessFacade.findByID(book.isbn()).isPresent()) {
                showModalToRedirectToOtherBookDetail(book);

            } else {
                showModalToSaveBook(book);
            }
        });


        DropShadow shadow = stylingDropShadow(8.0, 3.5, 8.0, Color.color(0, 0, 0, 0.3));
        coverImage.setEffect(shadow);

        Label titleLabel = new Label(book.title());

        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setFont(Font.font("Segoe UI Semibold", 14.0));
        VBox.setMargin(titleLabel, new Insets(8, 0, 0, 0));

        DropShadow boxShadow = stylingDropShadow(10.0, 4.5, 10.0, Color.color(0, 0, 0, 0.3));
        bookBox.setEffect(boxShadow);

        bookBox.getChildren().addAll(coverImage, titleLabel);

        return bookBox;
    }

    private DropShadow stylingDropShadow(double height, double radius, double width, Color color) {
        DropShadow shadow = new DropShadow();
        shadow.setHeight(height);
        shadow.setRadius(radius);
        shadow.setWidth(width);
        shadow.setColor(color);
        return shadow;
    }


    private void showModalToSaveBook(Book book) {
        Stage modalStage = new Stage();
        modalStage.setTitle("Sauvegarder le livre ");
        modalStage.initOwner(detailStage);
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Voulez-vous ajouter ce livre à votre bibliothéque ?");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));


        Button oui = new Button("Oui");
        Button non = new Button("Non");
        VBox layout = new VBox(15);
        String buttonStyle = "-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;";

        oui.setStyle(buttonStyle);
        non.setStyle(buttonStyle);

        oui.setOnAction(e -> {
            boolean isSaved = dataAccessFacade.saveBook(new UserBook(book.isbn(), UserManager.getUserId()));
            Button ok = new Button("OK");
            ok.setStyle(buttonStyle);
            if (isSaved) {
                layout.getChildren().clear();
                Label success = new Label("Livre enregistré avec succès !");
                success.setStyle("-fx-text-fill: white;");
                layout.getChildren().addAll(success, ok);

            } else {
                layout.getChildren().clear();
                Label error = new Label("Erreur lors de l'enregistrmeent du livre");
                error.setStyle("-fx-text-fill: white;");
                layout.getChildren().addAll(error, ok);


            }
            ok.setOnAction(event -> {
                modalStage.close();

            });

        });

        non.setOnAction(e -> {
            modalStage.close();

        });

        stylingLayout(layout);
        layout.getChildren().addAll(header, oui, non);


        Scene modalScene = new Scene(layout, 590, 200);
        modalStage.setScene(modalScene);

        modalStage.showAndWait();

    }

    private void showModalToRedirectToOtherBookDetail(Book book) {
        Stage modalStage = new Stage();
        modalStage.setTitle("Redirection vers un autre livre");
        modalStage.initOwner(detailStage);
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Souhaitez-vous voir les details de ce livre ?");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));


        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: white;");

        Button oui = new Button("Oui");
        Button non = new Button("Non");
        VBox layout = new VBox(15);
        String buttonStyle = "-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;";

        oui.setStyle(buttonStyle);
        non.setStyle(buttonStyle);

        oui.setOnAction(e -> {
            modalStage.close();
            openNewDetailView(book);


        });

        non.setOnAction(e -> {
            modalStage.close();

        });

        stylingLayout(layout);
        layout.getChildren().addAll(header, oui, non);


        Scene modalScene = new Scene(layout, 590, 200);
        modalStage.setScene(modalScene);

        modalStage.showAndWait();


    }


    private void loadImageAsync(ImageView imageView, String imageUrl) {
        imageLoadExecutor.submit(() -> {
            try {
                final Image image;
                String url = (imageUrl != null) ? imageUrl : DEFAULT_COVER;

                image = ImageUtils.getImage(url);

                Platform.runLater(() -> imageView.setImage(image));
            } catch (Exception e) {
                detailView.showAlert(Alert.AlertType.ERROR, "Erreur", "impossible du chargement de certaine image");
                System.err.println("Erreur de chargement d'image: " + e.getMessage());
            }
        });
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
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: white;");

        confirmButton.setOnAction(e -> {
            ReadingStatus selectedStatus = statusComboBox.getValue();

            if (selectedStatus != null) {
                boolean updated = dataAccessFacade.updateStatut(isbn, selectedStatus);
                if (updated) {
                    errorLabel.setVisible(false);
                    detailView.updateStatutInfo(convertingEnum(selectedStatus));
                    modalStage.close();
                } else {
                    errorLabel.setText("Erreur lors de la mise à jour du statut");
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


    private void preloadImages(List<Book> books) {
        executor.submit(() -> {
            for (Book book : books) {
                String url = (book.image() != null && !book.image().isEmpty()) ?
                        book.image() : DEFAULT_COVER;

                if (url != null && !url.isEmpty() && !ImageUtils.contains(url)) {
                    try {
                        Image image = new Image(url, true);
                        ImageUtils.addToCache(url, image);
                    } catch (Exception e) {
                        System.err.println("Erreur de préchargement: " + e.getMessage());
                    }
                }
            }
        });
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

    private void backToMain() {
        detailStage.close();

        Stage mainStage = new Stage();


    }


    private VBox createRandomRefreshButton() {
        VBox buttonBox = new VBox();
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPrefHeight(150.0);
        buttonBox.setPrefWidth(120.0);
        buttonBox.setStyle("-fx-background-color: #364155; -fx-background-radius: 8; -fx-padding: 5 5 5 5;");
        buttonBox.setPadding(new Insets(10, 10, 10, 10));

        Label refreshIcon = new Label("🔄");
        refreshIcon.setFont(Font.font("Segoe UI Bold", 24.0));
        refreshIcon.setTextFill(Color.WHITE);

        Label refreshLabel = new Label("Découvrir d'autres");
        refreshLabel.setTextFill(Color.WHITE);
        refreshLabel.setFont(Font.font("Segoe UI Semibold", 14.0));
        refreshLabel.setTextAlignment(TextAlignment.CENTER);
        refreshLabel.setWrapText(true);

        buttonBox.getChildren().addAll(refreshIcon, refreshLabel);

        DropShadow boxShadow = stylingDropShadow(10.0,4.5,10.0,Color.color(0, 0, 0, 0.3));
        buttonBox.setEffect(boxShadow);

        buttonBox.setOnMouseClicked(event -> randomRefreshBooks());
        buttonBox.setCursor(javafx.scene.Cursor.HAND);

        return buttonBox;
    }


    private void cleanup() {
        executor.shutdown();
        imageLoadExecutor.shutdown();
    }

    private void openNewDetailView(Book book) {
        cleanup();
        this.isbn = book.isbn();
        loadFXML();
    }


    @FXML
    private void addComment() {
        String comment_text = commentField.getText();
        if (comment_text.isEmpty() || comment_text.isBlank()) {
            detailView.showAlert(Alert.AlertType.WARNING, "Attention", "Le champ de commentaire ne peut pas être vide.");
        }
        LocalDate date_comment = LocalDate.parse(LocalDate.now().toString());
        Comment comment = new Comment(0, comment_text, date_comment, bookdetail.isbn(), UserManager.getUserId());
        if (dataAccessFacade.saveComment(comment)) {
            commentView.getChildren().clear();
            loadComments();
        }else{
            detailView.showAlert(Alert.AlertType.ERROR,"Commentaire non envoyé","Erreur lors de l'envoie du commentaire");
        }


    }


    private void loadComments() {
        List<Comment> allComments = dataAccessFacade.findAllCommentByISBN(isbn);
        Platform.runLater(() -> {

            if (allComments.isEmpty()) {
                VBox emptyCommentBox = createEmptyCommentState();
                detailView.addCommentsToContainer(emptyCommentBox);

                return;
            }

            for (Comment comment : allComments) {
                VBox commentBox = createCommentBox(comment);
                detailView.addCommentsToContainer(commentBox);
            }
        });
    }


    private VBox createEmptyCommentState() {
        VBox messageBox = new VBox();
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setPrefHeight(100.0);
        messageBox.setStyle("-fx-background-color: #364155; -fx-background-radius: 8; -fx-padding: 15;");

        Label emptyMessage = new Label("Aucun commentaire pour le moment. Soyez le premier à donner votre avis !");
        emptyMessage.setTextFill(Color.WHITE);
        emptyMessage.setFont(Font.font("Segoe UI", 14.0));
        emptyMessage.setWrapText(true);
        emptyMessage.setTextAlignment(TextAlignment.CENTER);

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.color(0, 0, 0, 0.25));
        shadow.setRadius(8);
        messageBox.setEffect(shadow);
        messageBox.getChildren().add(emptyMessage);

        return messageBox;
    }


    /**
     * Crée un élément visuel pour un commentaire
     */
    private VBox createCommentBox(Comment comment) {
        VBox commentBox = new VBox();
        commentBox.setStyle("-fx-background-color: #364155; -fx-background-radius: 8; -fx-padding: 15;");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox userInfo = new VBox();

        String username = UserManager.getUsername();

        Label usernameLabel = new Label(username);
        usernameLabel.setFont(Font.font("Segoe UI Bold", 15.0));
        usernameLabel.setTextFill(Color.WHITE);

        String dateText = formatCommentDate(comment.getComment_date());
        Label dateLabel = new Label(dateText);
        dateLabel.setFont(Font.font("Segoe UI", 12.0));
        dateLabel.setTextFill(Color.web("#cccccc"));

        userInfo.getChildren().addAll(usernameLabel, dateLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        header.getChildren().addAll(userInfo, spacer);
        VBox.setMargin(header, new Insets(0, 0, 10, 0));

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #4A5366;");
        separator.setEffect(new DropShadow(0, 0, 1, Color.color(0, 0, 0, 0.15)));
        VBox.setMargin(separator, new Insets(0, 0, 10, 0));

        Label contentLabel = new Label(comment.getComment_text());
        contentLabel.setTextFill(Color.WHITE);
        contentLabel.setWrapText(true);
        contentLabel.setFont(Font.font("Segoe UI", 14.0));

        // Ajout des éléments à la boîte de commentaire
        commentBox.getChildren().addAll(header, separator, contentLabel);

        // Effet d'ombre
        DropShadow boxShadow = stylingDropShadow(10.0,4.5,10.0,Color.color(0, 0, 0, 0.15));

        commentBox.setEffect(boxShadow);

        VBox.setMargin(commentBox, new Insets(0, 0, 15, 0));

        return commentBox;
    }

    /**
     * Formate la date du commentaire en texte relatif (ex: "Il y a 2 jours")
     */
    private String formatCommentDate(LocalDate commentDate) {
        LocalDate now = LocalDate.now();
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(commentDate, now);

        if (daysBetween == 0) {
            return "Aujourd'hui";
        } else if (daysBetween == 1) {
            return "Hier";
        } else if (daysBetween < 7) {
            return "Il y a " + daysBetween + " jours";
        } else if (daysBetween < 30) {
            long weeks = daysBetween / 7;
            return "Il y a " + weeks + (weeks > 1 ? " semaines" : " semaine");
        } else if (daysBetween < 365) {
            long months = daysBetween / 30;
            return "Il y a " + months + (" mois");
        } else {
            long years = daysBetween / 365;
            return "Il y a " + years + (years > 1 ? " ans" : " an");
        }
    }

}
