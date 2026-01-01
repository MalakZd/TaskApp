package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.taskapp.database.UserDAO;
import org.taskapp.models.User;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.taskapp.database.UserDAO;
import org.taskapp.models.User;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.taskapp.database.UserDAO;
import org.taskapp.models.User;



public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullnameField;
    @FXML private TextField emailField;

    @FXML
    private void handleRegister() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String fullname = fullnameField.getText();
        String email = emailField.getText();

        if(username.isEmpty() || password.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Username et mot de passe requis !");
            alert.showAndWait();
            return;
        }

        User user = new User(0, username, fullname, email);
        UserDAO.insert(user, password); // modifier DAO pour inclure mot de passe

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Utilisateur créé !");
        alert.showAndWait();

        // fermer la fenêtre ou retourner au login
    }
    @FXML
    private void openLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 400));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

