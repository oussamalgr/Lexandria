package be.esi.lexandria;

import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.presenter.BookDetailPresenter;
import be.esi.lexandria.presenter.LoginPresenter;
import be.esi.lexandria.view.BookDetailView;
import be.esi.lexandria.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application Lexandria
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        /*DataAccessFacade dataAccessFacade = new DataAccessFacade();

        BookDetailView bookDetailView = new BookDetailView(primaryStage);
        dataAccessFacade.login("jashan","jadoredevops");
        Book book = dataAccessFacade.findUserBookbyISBN(9780751584066L);
        BookDetailPresenter bookDetailPresenter = new BookDetailPresenter(bookDetailView,dataAccessFacade,primaryStage,book);*/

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