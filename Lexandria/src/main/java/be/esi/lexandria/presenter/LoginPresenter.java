package be.esi.lexandria.presenter;

import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.view.LoginView;
import be.esi.lexandria.view.MainView;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Presenter pour l'écran de connexion
 * Dans le pattern MVP, le Presenter gère la logique métier et fait le lien entre la vue et le modèle
 * Dans cette implémentation, il sert également de contrôleur FXML
 */
public class LoginPresenter {
    // Références aux composants FXML
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Button registerButton;
    @FXML private Text statusMessage;

    private final LoginView view;
    private final DataAccessFacade dataAccessFacade;
    private final Stage primaryStage;

    /**
     * Constructeur du presenter de connexion
     * @param view Vue à contrôler
     * @param dataAccessFacade Facade d'accès aux données
     * @param primaryStage Stage principal
     */
    public LoginPresenter(LoginView view, DataAccessFacade dataAccessFacade, Stage primaryStage) {
        this.view = view;
        this.dataAccessFacade = dataAccessFacade;
        this.primaryStage = primaryStage;

        // Charger le FXML et l'initialiser
        loadFXML();
    }

    /**
     * Charge et initialise le FXML
     */
    private void loadFXML() {
        try {
            // Charger le FXML en définissant ce presenter comme contrôleur
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/be/esi/lexandria/lexandria/login.fxml"));
            loader.setController(this);
            Parent root = loader.load();

            // Configurer la scène
            Scene scene = new Scene(root, 400, 300);

            // Passer les références des contrôles UI à la vue
            view.setUIControls(usernameField, passwordField, loginButton, registerButton, statusMessage);

            // Afficher la scène
            view.show(scene);

            // Initialiser les événements après le chargement FXML
            initEventHandlers();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la vue de connexion: " + e.getMessage());
        }
    }

    /**
     * Initialisation FXML appelée automatiquement après le chargement du FXML
     */
    @FXML
    private void initialize() {
        // Initialisation des composants si nécessaire
    }

    /**
     * Initialise les gestionnaires d'événements pour la vue
     */
    private void initEventHandlers() {
        // Gestionnaire pour le bouton de connexion
        loginButton.setOnAction(this::handleLogin);

        // Gestionnaire pour le bouton d'inscription
        registerButton.setOnAction(this::handleRegister);
    }

    /**
     * Gère la tentative de connexion
     */
    private void handleLogin(ActionEvent event) {
        String username = view.getUsernameFieldText();
        String password = view.getPasswordFieldText();

        // Valider les entrées
        if (username.isEmpty() || password.isEmpty()) {
            view.setStatusMessage("Veuillez remplir tous les champs");
            return;
        }

        // Tenter la connexion
        boolean success = dataAccessFacade.login(username, password);

        if (success) {
            // Ouvrir l'application principale
            openMainApplication();
        } else {
            view.setStatusMessage("Identifiants incorrects");
        }
    }

    /**
     * Gère la tentative d'inscription
     */
    private void handleRegister(ActionEvent event) {
        String username = view.getUsernameFieldText();
        String password = view.getPasswordFieldText();

        // Valider les entrées
        if (username.isEmpty() || password.isEmpty()) {
            view.setStatusMessage("Veuillez remplir tous les champs");
            return;
        }

        // Tenter l'inscription
        boolean success = dataAccessFacade.register(username, password);

        if (success) {
            view.setStatusMessage("Inscription réussie, vous pouvez vous connecter");
        } else {
            view.setStatusMessage("Erreur lors de l'inscription");
        }
    }

    /**
     * Ouvre l'application principale
     */
    private void openMainApplication() {
        // Fermer la fenêtre de connexion
        primaryStage.close();

        // Ouvrir l'application principale
        Stage mainStage = new Stage();

        // Créer la vue
        MainView mainView = new MainView(mainStage);

        // Créer le presenter qui va charger le FXML et initialiser la vue
        // Le MainPresenter va appeler mainView.show(scene) après avoir chargé le FXML
        MainPresenter mainPresenter = new MainPresenter(mainView, dataAccessFacade);
    }
}