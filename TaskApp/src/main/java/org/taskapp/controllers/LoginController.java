package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.taskapp.database.UserDAO;
import org.taskapp.models.User;
import org.taskapp.MainApp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.taskapp.database.UserDAO;
import org.taskapp.models.User;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        User user = UserDAO.login(username, password);
        if(user != null) {
            // connecter l'utilisateur
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Bienvenue " + user.getFullname());
            alert.showAndWait();

            // ouvrir la fenêtre HomeController
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Nom d'utilisateur ou mot de passe incorrect");
            alert.showAndWait();
        }
    }

    @FXML
    private void openRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/register.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 450));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
