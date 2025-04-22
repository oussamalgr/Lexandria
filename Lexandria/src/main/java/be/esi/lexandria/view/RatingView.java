package be.esi.lexandria.view;

import be.esi.lexandria.model.dto.Rating;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.stage.Stage;

public class RatingView {

    private final Stage stage;

    private Label error;

    private Spinner<Integer> romance_rating;


    private Spinner<Integer> thriller_rating;


    private Spinner<Integer> fantasy_rating;


    private Spinner<Integer> fun_rating;


    private Spinner<Integer> educational_rating;


    private Spinner<Integer> originality_rating;


    public RatingView(Stage stage) {
        this.stage = stage;
    }

    public void setUiControls(Spinner<Integer> originality_rating, Spinner<Integer> educational_rating, Spinner<Integer> fun_rating, Spinner<Integer> fantasy_rating, Spinner<Integer> thriller_rating, Spinner<Integer> romance_rating, Label error) {
        this.originality_rating = originality_rating;
        this.educational_rating = educational_rating;
        this.fun_rating = fun_rating;
        this.fantasy_rating = fantasy_rating;
        this.thriller_rating = thriller_rating;
        this.romance_rating = romance_rating;
        this.error = error;
    }


    public int getOrignilaty_rating() {
        return originality_rating.getValue();
    }

    public int getEducational_rating() {
        return educational_rating.getValue();
    }

    public int getFun_rating() {
        return fun_rating.getValue();
    }

    public int getFantasy_rating() {
        return fantasy_rating.getValue();
    }

    public int getThriller_rating() {
        return thriller_rating.getValue();
    }

    public int getRomance_rating() {
        return romance_rating.getValue();
    }

    public void show(Scene scene) {
        stage.setScene(scene);
        stage.show();
    }

    public void closeStage() {
        stage.close();
    }

    public void setError(String text){
        error.setText(text);
        error.setVisible(true);

    }


}
