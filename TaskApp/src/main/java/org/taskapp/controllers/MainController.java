package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.*;
import javafx.scene.control.Button;

import java.io.IOException;

public class MainController {

    @FXML private Button homeBtn;
    @FXML private Button profileBtn;
    @FXML private Button kanbanBtn;
    @FXML private StackPane mainContent;

    @FXML
    public void initialize() {
        // Boutons pour naviguer
        homeBtn.setOnAction(e -> loadPage("HomePage.fxml"));
        profileBtn.setOnAction(e -> loadPage("ProfilePage.fxml"));
        kanbanBtn.setOnAction(e -> loadPage("KanbanPage.fxml"));

        // Charger Home par défaut
        loadPage("HomePage.fxml");
    }

    private void loadPage(String fxmlFile) {
        try {
            Pane page = FXMLLoader.load(getClass().getResource("/org/taskapp/views/" + fxmlFile));
            mainContent.getChildren().clear();
            mainContent.getChildren().add(page);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
