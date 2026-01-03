package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.taskapp.database.UserDAO;
import org.taskapp.models.User;
import org.taskapp.MainApp;
import org.taskapp.utils.PasswordUtils;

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

        if (user != null) {

            // 1️⃣ Enregistrer l'utilisateur connecté (IMPORTANT)
            MainApp.setCurrentUser(user);

            Alert alert = new Alert(Alert.AlertType.INFORMATION,
                    "Bienvenue " + user.getFullname());
            alert.showAndWait();

            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/views/home.fxml")
                );
                Parent root = loader.load();

                // 2️⃣ Passer l'utilisateur au HomeController
                HomeController controller = loader.getController();
                controller.setUser(user);

                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(root, 900, 600));
                stage.setTitle("TaskApp - Mes Projets");
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {
            // 3️⃣ Gestion login invalide
            new Alert(
                    Alert.AlertType.ERROR,
                    "Nom d'utilisateur ou mot de passe incorrect"
            ).showAndWait();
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
