package be.esi.lexandria.model;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.login.UserManager;
import be.esi.lexandria.model.repository.BookRepository;
import be.esi.lexandria.model.repository.UserBookRepository;

import java.util.List;

public class Model {

    private UserBookRepository userBookRepository;
    private UserManager userManager;
    private BookRepository bookRepository;

    public Model() {
        this.bookRepository = new BookRepository();
        this.userManager = new UserManager();

    }

    public boolean login(String username, String password) {
        boolean isConnected = userManager.authenticate(username, password);
        if(isConnected){
            userBookRepository = new UserBookRepository();
        }
        return isConnected;
    }

    public void logout() {
        //TODO : Faire un système de logout
         userManager.logout();

    }

    public boolean register(String username, String password) {
        return userManager.register(username, password);
    }






}
