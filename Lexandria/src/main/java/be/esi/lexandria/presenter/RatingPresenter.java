package be.esi.lexandria.presenter;

import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.view.RatingView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.stage.Stage;

import java.io.IOException;

public class RatingPresenter {

    @FXML
    private Spinner<Integer> romance_rating;

    @FXML
    private Spinner<Integer> thriller_rating;

    @FXML
    private Spinner<Integer> fantasy_rating;

    @FXML
    private Spinner<Integer> fun_rating;

    @FXML
    private Spinner<Integer> educational_rating;

    @FXML
    private Spinner<Integer> originality_rating;

    @FXML
    private Label error;

    private RatingView ratingView;

    private DataAccessFacade dataAccessFacade;

    private Stage ratingStage;
    private long ISBN;

    public RatingPresenter(long ISBN, DataAccessFacade dataAccessFacade, Stage stage,RatingView view) {
        this.ISBN = ISBN;
        this.dataAccessFacade = dataAccessFacade;
        this.ratingView = view;
        this.ratingStage = stage;
        loadFXML();
    }


    private void loadFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/ratingPage.fxml"));

            loader.setController(this);
            Parent root = loader.load();
            Scene scene = new Scene(root, 750,470);
            ratingView.setUiControls(originality_rating,educational_rating,fun_rating,fantasy_rating,thriller_rating,romance_rating,error);
            ratingView.show(scene);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement  de la vue de connexion: " + e.getMessage());
        }
    }


    @FXML
    private void initialize() {
        error.setVisible(false);
    }


    @FXML
    private void registerRating(){

        int fun_rating = ratingView.getFun_rating();
        int originality_rating = ratingView.getOrignilaty_rating();
        int educational_rating = ratingView.getEducational_rating();
        int thriller_rating = ratingView.getThriller_rating();
        int fantasy_rating = ratingView.getFantasy_rating();
        int romance_rating = ratingView.getRomance_rating();
        Rating rating = new Rating(ISBN,romance_rating,thriller_rating,fantasy_rating,fun_rating,educational_rating,originality_rating, UserManager.getUserId());
        if(dataAccessFacade.updateRating(ISBN,romance_rating,fun_rating,fantasy_rating,thriller_rating,educational_rating,originality_rating)){
            dataAccessFacade.saveRate(rating);
            ratingView.closeStage();
        }else{
            ratingView.setError("Une erreur s'est produite, veuillez réessayer ou contacter l'administration");
        }

    }


    @FXML
    private void closeRate(){
        ratingView.closeStage();
    }




}
