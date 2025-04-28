package be.esi.lexandria;


import be.esi.lexandria.model.DataAccessFacade;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.presenter.BookDetailPresenter;
import be.esi.lexandria.view.BookDetailView;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {
    public static void main(String[] args) {

        launch(args);

    }

    @Override
    public void start(Stage stage) throws Exception {
        BookDetailView view = new BookDetailView(stage);
        DataAccessFacade data = new DataAccessFacade();

        BookDetailPresenter controller = new BookDetailPresenter(view,data,stage,9658742365L);
/*
        fxmlLoader.setController(controller);
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root, 1500, 700);
        stage.setTitle("Gestionnaire de bibliothèque");
        stage.setScene(scene);
        stage.show();
*/

    }
}
