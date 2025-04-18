package be.esi.lexandria.view;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Vue de l'écran de connexion
 * Dans le pattern MVP, la vue expose uniquement l'interface pour la mise à jour par le Presenter
 */
public class LoginView {
    private final Stage stage;

    // Références aux éléments de la vue (injectés par le Presenter)
    private TextField usernameField;
    private PasswordField passwordField;
    private Button loginButton;
    private Button registerButton;
    private Text statusMessage;

    /**
     * Constructeur de la vue de connexion
     * @param stage Stage à utiliser pour cette vue
     */
    public LoginView(Stage stage) {
        this.stage = stage;
    }

    /**
     * Définit les références aux éléments de la vue
     * Cette méthode sera appelée par le Presenter après l'initialisation FXML
     */
    public void setUIControls(TextField usernameField, PasswordField passwordField,
                              Button loginButton, Button registerButton, Text statusMessage) {
        this.usernameField = usernameField;
        this.passwordField = passwordField;
        this.loginButton = loginButton;
        this.registerButton = registerButton;
        this.statusMessage = statusMessage;
    }

    /**
     * Affiche la scène sur le stage
     */
    public void show(Scene scene) {
        stage.setTitle("Lexandria - Connexion");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Obtient le texte du champ de nom d'utilisateur
     * @return Le texte du champ
     */
    public String getUsernameFieldText() {
        return usernameField.getText();
    }

    /**
     * Obtient le texte du champ de mot de passe
     * @return Le texte du champ
     */
    public String getPasswordFieldText() {
        return passwordField.getText();
    }

    /**
     * Modifie le message d'état
     * @param message Message à afficher
     */
    public void setStatusMessage(String message) {
        statusMessage.setText(message);
    }

    /**
     * Renvoie le stage associé à cette vue
     */
    public Stage getStage() {
        return stage;
    }
}