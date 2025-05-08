package be.esi.lexandria.presenter;

import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Comment;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.ReadingStatus;
import be.esi.lexandria.model.util.AmazonBookSearcher;
import be.esi.lexandria.model.util.ClubBookSearcher;
import be.esi.lexandria.model.util.FnacBookSearcher;
import be.esi.lexandria.model.util.WebSearcher;
import be.esi.lexandria.view.BookDetailView;
import be.esi.lexandria.view.MainView;
import be.esi.lexandria.view.RatingView;
import javafx.application.Platform;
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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static javafx.stage.Modality.WINDOW_MODAL;


public class BookDetailPresenter {

    @FXML private ImageView cover;
    @FXML private Label title;
    @FXML private Label summary;
    @FXML private Label author;
    @FXML private HBox booksContainer;
    @FXML private Label publisher;
    @FXML private Label total_pages;
    @FXML private Label suggestions;
    @FXML private Label startRead;
    @FXML private Label endRead;
    @FXML private Label statut;
    @FXML private TextArea commentField;
    @FXML private Label secondTitle;
    @FXML private VBox commentView;
    @FXML private Label currentPage;
    @FXML private Label settings;

    private WebSearcher webSearcher;
    private BookDetailView detailView;
    private List<Book> authorBooks;
    private Book bookdetail;
    private final DataAccessFacade dataAccessFacade;
    private ExecutorService imageLoadExecutor;
    private ExecutorService executor;
    private static final String DEFAULT_COVER = BookDetailPresenter.class.getResource("/be/esi/lexandria/lexandria/default_image/book-cover-unavailable.png").toString();
    private final int BOOKS_PER_PAGE = 6;

    public BookDetailPresenter(BookDetailView view, DataAccessFacade dataAccessFacade, Book book) {
        this.detailView = view;
        this.dataAccessFacade = dataAccessFacade;
        this.bookdetail = book;
        loadFXML();
    }
    
    private void loadFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/detailpage.fxml"));

            loader.setController(this);
            Parent root = loader.load();
            Scene scene = new Scene(root, 1500, 800);
            detailView.setUiControls(cover, title, summary, author, booksContainer, publisher,
                    total_pages, suggestions, statut, commentView, commentField, currentPage,
                    secondTitle, startRead, endRead, settings);
            detailView.show(scene);
            executor = Executors.newSingleThreadExecutor();
            // créée 3 threads => utile pour charger les images
            imageLoadExecutor = Executors.newFixedThreadPool(3);
            loadDataAsync();
            detailView.closeThread(this::cleanup);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement  de la vue de connexion: " + e.getMessage());
        }
    }


    /**
     * Initializes and populates the UI components with book details retrieved from the data access layer.
     */
    private void loadDataAsync() {
        CompletableFuture.runAsync(() -> {
            Book book = bookdetail;
            Platform.runLater(() -> {
                updateBookDetails(book);
                loadBookStatus(book.isbn());
                loadAuthorBooks(book.author());
                loadComments();
            });
        }, executor);
    }


    private void updateBookDetails(Book book) {
        try {
            int curr_page = dataAccessFacade.getCurrentPage(book.isbn());
            LocalDate started_book_read = dataAccessFacade.getStartedBookDate(book.isbn());
            LocalDate ended_book_read = dataAccessFacade.getEndedBookDate(book.isbn());
            detailView.setBookInfo(book.title(), book.summary(), book.author(), book.publishers(), book.nbPages(),
                    curr_page, started_book_read, ended_book_read);

            String imageUrl = (book.image() == null || book.image().isEmpty()) ? DEFAULT_COVER : book.image();
            System.out.println("Cover : "+cover);
            System.out.println("imageUrl" + imageUrl);
            loadImageAsync(cover, imageUrl);
        } catch (Exception e) {
            detailView.showAlert(Alert.AlertType.ERROR,"Erreur","Erreur lors de la mise à jour de l'interface");
            System.err.println("Erreur lors de la mise à jour de l'interface: " + e.getMessage());
        }
    }

    private void loadBookStatus(long isbn) {
        try {
            ReadingStatus status = dataAccessFacade.get_status(isbn);
            final String statusMessage = convertingEnum(status);
            statut.setText("Statut : " + statusMessage);
        } catch (Exception e) {
            System.err.println(": " + e.getMessage());
            detailView.showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement du statut");

        }
    }

    private void loadAuthorBooks(String authorName) {
        try {
            List<Book> books = dataAccessFacade.findBookByAuthor(bookdetail.author());
            authorBooks = new ArrayList<>(books);
            authorBooks.removeIf(b -> b.isbn() == bookdetail.isbn());
            initSuggestedBooks();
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
        authorBooks.removeIf(book -> book.isbn() == bookdetail.isbn());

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
        authorBooks.clear();
        authorBooks.addAll(shuffledBooks);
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
            if (dataAccessFacade.findUserBookByID(book.isbn()).isPresent()) {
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
        modalStage.initOwner(detailView.getStage());
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Voulez-vous ajouter ce livre à votre bibliothéque ?");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));


        Button yes = new Button("Oui");
        Button no = new Button("Non");
        VBox layout = new VBox(15);
        String buttonStyle = "-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;";

        yes.setStyle(buttonStyle);
        no.setStyle(buttonStyle);

        yes.setOnAction(e -> {
            boolean isSaved = dataAccessFacade.saveUserBook(new UserBook(book.isbn(), UserManager.getUserId()));
            Button ok = new Button("OK");
            ok.setStyle(buttonStyle);
            if (isSaved) {
                Label success = new Label("Livre enregistré avec succès !");
                success.setStyle("-fx-text-fill: white;");
                layout.getChildren().clear();
                layout.getChildren().addAll(success, ok);

            } else {
                layout.getChildren().clear();
                Label error = new Label("Erreur lors de l'enregistrmeent du livre");
                error.setStyle("-fx-text-fill: white;");
                layout.getChildren().addAll(error, ok);

            }
            ok.setOnAction(event -> modalStage.close());
        });
        no.setOnAction(e -> modalStage.close());

        stylingLayout(layout);
        layout.getChildren().addAll(header, yes, no);

        Scene modalScene = new Scene(layout, 590, 200);
        modalStage.setScene(modalScene);

        modalStage.showAndWait();

    }

    private void showModalToRedirectToOtherBookDetail(Book book) {
        Stage modalStage = new Stage();
        modalStage.setTitle("Redirection vers un autre livre");
        modalStage.initOwner(detailView.getStage());
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Souhaitez-vous voir les details de ce livre ?");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: white;");

        Button yes = new Button("Oui");
        Button no = new Button("Non");
        VBox layout = new VBox(15);
        String buttonStyle = "-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;";

        yes.setStyle(buttonStyle);
        no.setStyle(buttonStyle);

        yes.setOnAction(e -> {
            modalStage.close();
            openNewDetailView(book);


        });

        no.setOnAction(e -> {
            modalStage.close();

        });

        stylingLayout(layout);
        layout.getChildren().addAll(header, yes, no);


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
        modalStage.initOwner(detailView.getStage());
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Sélectionnez un nouveau statut");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));

        ComboBox<ReadingStatus> statusComboBox = new ComboBox<>();
        stylingComboBox(statusComboBox);


        Button confirmButton = new Button("Mettre à jour");
        confirmButton.setStyle("-fx-background-color: #4A7AB8; -fx-text-fill: white; -fx-cursor: hand;");

        confirmButton.setOnAction(e -> {
            ReadingStatus selectedStatus = statusComboBox.getValue();

            if (selectedStatus != null) {
                boolean updated = dataAccessFacade.updateStatus(bookdetail.isbn(), selectedStatus);
                if (updated) {
                    detailView.updateStatusInfo(convertingEnum(selectedStatus));
                    updateBookDetails(bookdetail);
                    modalStage.close();
                } else {
                    detailView.showAlert(Alert.AlertType.WARNING,"Erreur","Erreir lors de la mise à jour du statut");

                    System.err.println("Échec de mise à jour du statut.");
                }

            }
        });

        VBox layout = new VBox(15);
        stylingLayout(layout);
        layout.getChildren().addAll(header, statusComboBox, confirmButton);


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


        statusComboBox.setValue(dataAccessFacade.get_status(bookdetail.isbn()));
        statusComboBox.setPrefWidth(250);
    }


    @FXML
    private void showUpDeleteBookModal() {
        Stage modalStage = new Stage();
        modalStage.setTitle("Suppression d'un livre");
        modalStage.initOwner(detailView.getStage());
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Êtes-vous sûr de vouloir supprimer " + bookdetail.title() + " de votre bibliothéque ?");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));

        HBox hbox = new HBox(15);
        hbox.setAlignment(Pos.CENTER);

        Button yes = new Button("Oui");
        Button no = new Button("Non");

        String buttonStyle = "-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;";

        yes.setStyle(buttonStyle);
        no.setStyle(buttonStyle);

        yes.setOnAction(e -> {
            boolean isDeleted = dataAccessFacade.delete_book_from_user_library(bookdetail.isbn());
            //todo : Une fonction permettant de retourner à la page précédente (ou) menu principale
            if (isDeleted) {
                modalStage.close();
                backToMain();
            }
        });

        no.setOnAction(e -> {
            modalStage.close();

        });

        hbox.getChildren().addAll(no, yes);

        VBox layout = new VBox(15);
        stylingLayout(layout);

        layout.getChildren().addAll(header, hbox);

        Scene modalScene = new Scene(layout, 620, 200);
        modalStage.setScene(modalScene);
        modalStage.showAndWait();
    }


    @FXML
    private void backToMain() {
        cleanup();
        Stage mainStage = new Stage();
        MainView mainView = new MainView(detailView.getStage());
        MainPresenter mainPresenter = new MainPresenter(mainView, dataAccessFacade);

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

        DropShadow boxShadow = stylingDropShadow(10.0, 4.5, 10.0, Color.color(0, 0, 0, 0.3));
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
        this.bookdetail = book;
        loadFXML();
    }


    @FXML
    private void addComment() {
        String comment_text = detailView.getCommentFieldText();
        if (comment_text.isEmpty() || comment_text.isBlank()) {
            detailView.showAlert(Alert.AlertType.WARNING, "Attention", "Le champ de commentaire ne peut pas être vide.");
        }

        LocalDate date_comment = LocalDate.parse(LocalDate.now().toString());
        Comment comment = new Comment(0, comment_text, date_comment, bookdetail.isbn(), UserManager.getUserId());
        if (dataAccessFacade.saveComment(comment)) {
            commentView.getChildren().clear();
            loadComments();

        } else {
            detailView.showAlert(Alert.AlertType.ERROR, "Commentaire no envoyé", "Erreur lors de l'envoie du commentaire");
        }

    }

    private void loadComments() {
        List<Comment> allComments = dataAccessFacade.findAllCommentByISBN(bookdetail.isbn());
        if (allComments.isEmpty()) {
            VBox emptyCommentBox = createEmptyCommentState();
            detailView.addCommentsToContainer(emptyCommentBox);
            return;
        }

        allComments.sort((comment1, comment2) -> {
            int dateCompare = comment2.getComment_date().compareTo(comment1.getComment_date());

            if (dateCompare == 0) {
                return Integer.compare(comment2.getId(), comment1.getId());
            }

            return dateCompare;
        });
        for (Comment comment : allComments) {
            VBox commentBox = createCommentBox(comment);
            detailView.addCommentsToContainer(commentBox);
        }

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
        String username = comment.getPseudo();
        Label usernameLabel = new Label(username);
        usernameLabel.setFont(Font.font("Segoe UI Bold", 15.0));
        usernameLabel.setTextFill(Color.WHITE);

        String dateText = formatCommentDate(comment.getComment_date());
        Label dateLabel = new Label(dateText);
        dateLabel.setFont(Font.font("Segoe UI", 12.0));
        dateLabel.setTextFill(Color.web("#cccccc"));

        userInfo.getChildren().addAll(usernameLabel, dateLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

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
        DropShadow boxShadow = stylingDropShadow(10.0, 4.5, 10.0, Color.color(0, 0, 0, 0.15));
        commentBox.setEffect(boxShadow);

        VBox.setMargin(commentBox, new Insets(0, 0, 15, 0));

        return commentBox;
    }

    /**
     * Formate la date du commentaire en texte relatif (ex: "Il y a 2 jours")
     */
    private String formatCommentDate(LocalDate commentDate) {
        LocalDate now = LocalDate.now();
        long daysBetween = ChronoUnit.DAYS.between(commentDate, now);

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

    @FXML
    private void rateBook() {
        Stage modalStage = new Stage();
        modalStage.setTitle(" noter le livre ");
        modalStage.initOwner(detailView.getStage());
        modalStage.initModality(WINDOW_MODAL);
        RatingView ratingView = new RatingView(modalStage);
        RatingPresenter ratingPresenter = new RatingPresenter(bookdetail.isbn(), dataAccessFacade, modalStage, ratingView);

    }


    @FXML
    private void redirectFnac() {
        webSearcher = new FnacBookSearcher();
        String bookIsbn = String.valueOf(bookdetail.isbn());
        webSearcher.getBookResults(bookIsbn);

    }

    @FXML
    private void redirectClub() {
        webSearcher = new ClubBookSearcher();
        String bookIsbn = String.valueOf(bookdetail.isbn());
        webSearcher.getBookResults(bookIsbn);
    }

    @FXML
    private void redirectAmazon() {
        webSearcher = new AmazonBookSearcher();
        String bookIsbn = String.valueOf(bookdetail.isbn());
        webSearcher.getBookResults(bookIsbn);
    }


    @FXML
    private void handleMouseEnteredSettings() {
        detailView.setSettingsStyle();

    }

    @FXML
    private void openSettings() {
        Stage modalStage = new Stage();
        modalStage.setTitle("Paramètres");
        modalStage.initOwner(detailView.getStage());
        modalStage.initModality(WINDOW_MODAL);

        Label header = new Label("Configuration de votre livre");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));


        HBox page = settingUpdateCurrentPage();
        HBox startRead = settingDatePicker(true);
        HBox endRead = settingDatePicker(false);
        Button validate = new Button("Valider");
        VBox layout = new VBox(15);
        validate.setStyle("-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;");


        stylingLayout(layout);
        layout.getChildren().addAll(header, page, startRead, endRead);


        Scene modalScene = new Scene(layout, 590, 200);
        modalStage.setScene(modalScene);
        modalStage.showAndWait();


    }


    private HBox settingUpdateCurrentPage() {
        HBox currentPage = new HBox(10);
        Label header = new Label("Progression de lecture : ");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));
        TextField currentPageInput = new TextField();
        Button validate = new Button("Changer");
        validate.setOnAction(e -> {
            try {
                int current_page = Integer.parseInt(currentPageInput.getText());
                if (dataAccessFacade.updateCurrentPage(bookdetail.isbn(), current_page)) {
                    loadBookStatus(bookdetail.isbn());
                    updateBookDetails(bookdetail);
                } else {
                    detailView.showAlert(Alert.AlertType.WARNING, "Attention", "Vous avez dépassé le nombre de pages total !");
                }
            } catch (NumberFormatException ex) {
                detailView.showAlert(Alert.AlertType.ERROR, "Erreur", "Caractères invalide : " + currentPageInput.getText());
            }


        });
        currentPage.setAlignment(Pos.CENTER);
        validate.setStyle("-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;");
        currentPage.getChildren().addAll(header, currentPageInput, validate);
        return currentPage;


    }


    private HBox settingDatePicker(boolean isStart) {
        HBox dateBox = new HBox(10);
        dateBox.setAlignment(Pos.CENTER);

        Label header = new Label(isStart ? "Début de lecture :" : "Fin de lecture : ");
        header.setFont(Font.font("Segoe UI Bold", 16));
        header.setTextFill(Color.web("white"));

        DatePicker datePicker = new DatePicker();
        datePicker.setEditable(false);
        Button validate = new Button("Changer");
        validate.setStyle("-fx-background-color: #3B5998; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-cursor: hand; -fx-background-radius: 4;");

        validate.setOnAction(e -> {
            LocalDate date = datePicker.getValue();
            if (date == null) {
                detailView.showAlert(Alert.AlertType.WARNING, "Date incorrecte", "Merci de remplir le champ");
            } else {
                if (isStart) {
                    dataAccessFacade.update_date_started(bookdetail.isbn(), date);
                } else {
                    boolean isUpdated = dataAccessFacade.update_date_finished(bookdetail.isbn(), date);
                    if (!isUpdated) {
                        detailView.showAlert(Alert.AlertType.WARNING, "Date incorrecte", "Merci de ne pas finir un livre avant de l'avoir commencé");
                    }
                }
                updateBookDetails(bookdetail);
            }
        });

        dateBox.getChildren().addAll(header, datePicker, validate);
        return dateBox;
    }

}
