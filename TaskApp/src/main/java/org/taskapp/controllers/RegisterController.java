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
import org.taskapp.MainApp;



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
        UserDAO.insert(user, password);

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Utilisateur créé !");
        alert.showAndWait();

        // 🔥 Passer au formulaire de login via MainApp
        MainApp.showLoginPage();
    }

    @FXML
    private void openLogin() {
        MainApp.showLoginPage();
    }


}

