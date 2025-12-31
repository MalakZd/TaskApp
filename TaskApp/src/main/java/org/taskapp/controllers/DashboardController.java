package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class DashboardController {

    @FXML
    private FlowPane projectsPane;

    @FXML
    private void handleAddProject() {
        VBox card = createProjectCard("Nouveau Projet");
        projectsPane.getChildren().add(card);
    }

    private VBox createProjectCard(String projectName) {
        VBox card = new VBox();
        card.getStyleClass().add("project-card");
        card.setSpacing(10);

        Label title = new Label("Projet Test");
        title.getStyleClass().add("project-card-label");

        Label progress = new Label("Progression: 50%");
        progress.getStyleClass().add("project-card-detail");

        Label tasks = new Label("Tâches: 3/5");
        tasks.getStyleClass().add("project-card-detail");

        card.getChildren().addAll(title, progress, tasks);
        projectsPane.getChildren().add(card);


        return card;
    }
}
