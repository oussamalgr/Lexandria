package be.esi.lexandria;

import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.presenter.LoginPresenter;
import be.esi.lexandria.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application Lexandria
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Créer la façade d'accès aux données
        DataAccessFacade dataAccessFacade = new DataAccessFacade();

        // Créer la vue de connexion
        LoginView loginView = new LoginView(primaryStage);

        // Créer le presenter qui va charger le FXML et initialiser la vue
        LoginPresenter loginPresenter = new LoginPresenter(loginView, dataAccessFacade, primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}