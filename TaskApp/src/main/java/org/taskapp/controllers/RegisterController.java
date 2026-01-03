package org.taskapp.controllers;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.taskapp.database.UserDAO;
import org.taskapp.models.User;
import javafx.scene.control.*;
import javafx.scene.control.*;
import org.taskapp.MainApp;
import org.taskapp.utils.PasswordUtils;


public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullnameField;
    @FXML private TextField emailField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    private void handleRegister() {

        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String fullname = fullnameField.getText();
        String email = emailField.getText();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Tous les champs sont requis").show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            new Alert(Alert.AlertType.ERROR, "Les mots de passe ne correspondent pas").show();
            return;
        }

        if (UserDAO.findByUsername(username) != null) {
            new Alert(Alert.AlertType.ERROR, "Nom d'utilisateur déjà utilisé").show();
            return;
        }

        // 🔐 HASH DU MOT DE PASSE
        String hashedPassword = PasswordUtils.hashPassword(password);

        User user = new User(0, username, fullname, email);
        UserDAO.insert(user, hashedPassword);

        new Alert(Alert.AlertType.INFORMATION, "Compte créé avec succès").show();

        MainApp.showLoginPage();
    }


    @FXML
    private void openLogin() {
        MainApp.showLoginPage();
    }


}

