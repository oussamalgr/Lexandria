package be.esi.lexandria;

import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.presenter.BookDetailPresenter;
import be.esi.lexandria.presenter.LoginPresenter;
import be.esi.lexandria.view.BookDetailView;
import be.esi.lexandria.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

import java.time.LocalDate;


public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DataAccessFacade dataAccessFacade = new DataAccessFacade();
        /*

        LoginView loginView = new LoginView(primaryStage);
        LoginPresenter loginPresenter = new LoginPresenter(loginView,dataAccessFacade,primaryStage);
*/
        BookDetailView bookDetailView = new BookDetailView(primaryStage);

        dataAccessFacade.login("jashan","jadoredevops");
        Book book = new Book(
                9780751584066L,
                "J.K Rowling",
                "Sang Trouble",
                "Cinquième tome des enquêtes de Cormoran Strike, le détective est plongé dans une affaire de famille et d'héritage.",
                "https://ia800104.us.archive.org/view_archive.php?archive=/21/items/olcovers99/olcovers99.zip&file=992006.jpg",
                927,
                "Bloomsbury Publishing",
                LocalDate.parse("2020-09-15"),
                LocalDate.parse("2025-04-19")
        );
        BookDetailPresenter bookDetailPresenter = new BookDetailPresenter(bookDetailView,dataAccessFacade,primaryStage,book);

    }

    public static void main(String[] args) {
        launch(args);
    }
}