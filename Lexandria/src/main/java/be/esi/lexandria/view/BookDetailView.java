package be.esi.lexandria.view;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BookDetailView {

    private final Stage stage;
    private ImageView couverture;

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

    public BookDetailView(Stage stage){

        this.stage = stage;
    }




    public void setUiControls(ImageView couverture,Label title,Label summary,Label author, HBox booksContainer, Label publisher, Label total_pages,Label suggestions,Label statut,VBox comments,TextArea commentField){
        this.title = title;
        this.couverture = couverture;
        this.summary = summary;
        this.author = author;
        this.booksContainer = booksContainer;
        this.publisher = publisher;
        this.total_pages = total_pages;
        this.suggestions = suggestions;
        this.statut = statut;
        this.commentView = comments;
        this.commentField = commentField;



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


}
