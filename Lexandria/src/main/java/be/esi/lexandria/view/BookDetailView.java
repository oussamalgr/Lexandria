package be.esi.lexandria.view;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;


/**
 * View class responsible for displaying detailed information about a selected book,
 * including metadata, reading progress, and user comments.
 */
public class BookDetailView {

    private final Stage stage;
    private ImageView cover;

    private Label title;

    private Label summary;

    private Label author;


    private HBox booksContainer;

    private Label publisher;

    private VBox commentView;

    private Label total_pages;

    private Label suggestions;

    private Label status;

    private TextArea commentField;

    private Label secondTitle;

    private Label currentPage;

    private Label startRead;
    private Label endRead;
    private Label settings;
    /**
     * Constructor that initializes the view with the primary stage.
     *
     * @param stage the JavaFX stage used to display the view
     */
    public BookDetailView(Stage stage){
        this.stage = stage;
    }



    /**
     * Initializes the UI controls of the view.
     *
     * @param cover         the image view for the book cover
     * @param title         the label for the book title
     * @param summary       the label for the book summary
     * @param author        the label for the book author
     * @param booksContainer the container for additional book covers
     * @param publisher     the label for the publisher
     * @param total_pages   the label for the number of pages
     * @param suggestions   the label showing other suggestions
     * @param status        the label for the reading status
     * @param comments      the container for comments
     * @param commentField  the text area where users can input a comment
     * @param currentPage   the label showing reading progress
     * @param secondTitle   the label repeating the book title
     * @param startRead     the label showing the start reading date
     * @param endRead       the label showing the end reading date
     * @param settings      the label for the settings
     */
    public void setUiControls(ImageView cover,Label title,Label summary,Label author,
                              HBox booksContainer, Label publisher, Label total_pages,Label suggestions,
                              Label status,VBox comments,TextArea commentField,Label currentPage,Label secondTitle,
                              Label startRead, Label endRead,Label settings){
        this.title = title;
        this.cover = cover;
        this.summary = summary;
        this.author = author;
        this.booksContainer = booksContainer;
        this.publisher = publisher;
        this.total_pages = total_pages;
        this.suggestions = suggestions;
        this.status = status;
        this.commentView = comments;
        this.commentField = commentField;
        this.currentPage = currentPage;
        this.secondTitle = secondTitle;
        this.startRead = startRead;
        this.endRead = endRead;
        this.settings = settings;

    }


    /**
     * Displays the scene in the stage.
     *
     * @param scene the scene to be shown
     */
    public void show(Scene scene){
        stage.setTitle(title.getText());
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Retrieves and clears the content of the comment input field.
     *
     * @return the user's comment
     */
    public String getCommentFieldText(){
        String comment = commentField.getText();
        commentField.clear();
        return comment;
    }

    /**
     * Adds a comment box to the comment container.
     *
     * @param box the comment view to be added
     */
    public void addCommentsToContainer(VBox box){
        commentView.getChildren().add(box);
    }


    /**
     * Updates the reading status label.
     *
     * @param msg the status message to be displayed
     */
    public void updateStatusInfo(String msg){
        status.setText("Statut : " + msg);
    }

    /**
     * Gets the main stage.
     *
     * @return the JavaFX stage
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Adds a book representation (usually a cover) to the horizontal container.
     *
     * @param cover the book view to add
     */
    public void addBookToContainer(VBox cover){
        booksContainer.getChildren().add(cover);

    }

    public void setStatus(String text){
        status.setText(text);
    }

    /**
     * Displays an alert dialog.
     *
     * @param type    the type of alert
     * @param title   the title of the alert
     * @param content the content message of the alert
     */
    public void showAlert(Alert.AlertType type,String title,String content){
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(stage);
        alert.showAndWait();
    }


    /**
     * Sets the book metadata information to be displayed.
     *
     * @param title        the title of the book
     * @param summary      the summary of the book
     * @param author       the author of the book
     * @param publishers   the publisher name
     * @param nbPages      the number of pages
     * @param currentPage  the current page the user is on
     * @param started_book the date the user started reading
     * @param ended_book   the date the user finished reading
     */
    public void setBookInfo(String title, String summary, String author, String publishers, int nbPages, int currentPage,
                            LocalDate started_book,LocalDate ended_book){
        this.title.setText(title);
        this.secondTitle.setText("Titre : " + title);
        this.summary.setText((summary == null || summary.isEmpty()) ?
                "Cet ouvrage n'a pas de résumé disponible pour le moment." :
                summary);
        this.author.setText(author == null ?
                "Auteur inconnu" :
                "Auteur : " + author);
        this.publisher.setText((publishers == null || publishers.isEmpty()) ?
                "Maison d'édition : ?" :
                "Maison d'édition : " + publishers);
        this.total_pages.setText(nbPages == 0 ?
                "Nombre de pages : ?" :
                "Nombre de pages : " + nbPages);
        this.suggestions.setText("L'auteur de " + title + " a aussi écrit");
        this.currentPage.setText("Progression de lecture : " +  currentPage);
        this.startRead.setText(started_book== null ?
                "Livre commencé : ?"  : "Livre commencé : "+ started_book);
        this.endRead.setText(ended_book == null ?
                "Livre terminé : ?"  : "Livre terminé  : "+ ended_book);

    }

    /**
     * Applies a hand cursor style to the settings label.
     */
  public void setSettingsStyle(){
      settings.setStyle("-fx-cursor: hand;");

  }
    /**
     * Sets a cleanup action to be executed when the window is closed.
     *
     * @param cleanup the action to run on close
     */
    public void closeThread(Runnable cleanup) {
        stage.setOnCloseRequest(event -> cleanup.run());
    }




}
