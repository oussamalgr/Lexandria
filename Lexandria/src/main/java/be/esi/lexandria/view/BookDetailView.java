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

    private Label statut;

    private TextArea commentField;

    private Label secondTitle;

    private Label currentPage;

    private Label startRead;
    private Label endRead;
    private Label settings;

    public BookDetailView(Stage stage){
        this.stage = stage;
    }




    public void setUiControls(ImageView cover,Label title,Label summary,Label author,
                              HBox booksContainer, Label publisher, Label total_pages,Label suggestions,
                              Label statut,VBox comments,TextArea commentField,Label currentPage,Label secondTitle,
                              Label startRead, Label endRead,Label settings){
        this.title = title;
        this.cover = cover;
        this.summary = summary;
        this.author = author;
        this.booksContainer = booksContainer;
        this.publisher = publisher;
        this.total_pages = total_pages;
        this.suggestions = suggestions;
        this.statut = statut;
        this.commentView = comments;
        this.commentField = commentField;
        this.currentPage = currentPage;
        this.secondTitle = secondTitle;
        this.startRead = startRead;
        this.endRead = endRead;
        this.settings = settings;

    }

    public void show(Scene scene){
        stage.setTitle(title.getText());
        stage.setScene(scene);
        stage.show();
    }

    public String getCommentFieldText(){
        String comment = commentField.getText();
        commentField.clear();
        return comment;
    }


    public void addCommentsToContainer(VBox box){
        commentView.getChildren().add(box);
    }

    public void updateStatutInfo(String msg){
        statut.setText("Status : " + msg);
    }


    public Stage getStage() {
        return stage;
    }

    public void addBookToContainer(VBox cover){

        booksContainer.getChildren().add(cover);

    }

    public void addEmptyMsgtoBookContainer(VBox vbox){
        booksContainer.getChildren().add(vbox);
    }

    public void showAlert(Alert.AlertType type,String title,String content){
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(stage);
        alert.showAndWait();
    }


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

  public void setSettingsStyle(){
      settings.setStyle("-fx-cursor: hand;");

  }

    public void closeThread(Runnable cleanup) {
        stage.setOnCloseRequest(event -> cleanup.run());
    }




}
