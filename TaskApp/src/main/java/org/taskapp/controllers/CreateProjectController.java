package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.taskapp.database.ProjectDAO;
import org.taskapp.models.Project;
//testing
//another test
public class CreateProjectController {

//    @FXML private TextField projectNameField;
//    @FXML private TextArea projectDescField;
//    @FXML private Button createBtn, cancelBtn;
//
//    private Runnable onProjectCreated;
//
//    public void setOnProjectCreated(Runnable callback) {
//        this.onProjectCreated = callback;
//    }
//
//    @FXML
//    private void initialize() {
//        createBtn.setOnAction(e -> createProject());
//        cancelBtn.setOnAction(e -> closeWindow());
//    }
//
//    private void createProject() {
//        String name = projectNameField.getText().trim();
//        String desc = projectDescField.getText().trim();
//        if (name.isEmpty()) return;
//
//        Project project = new Project(name, desc);
//        ProjectDAO.insert(project); // ✅ Sauvegarde SQLite
//
//        if (onProjectCreated != null) onProjectCreated.run();
//        closeWindow();
//    }
//
//    private void closeWindow() {
//        Stage stage = (Stage) cancelBtn.getScene().getWindow();
//        stage.close();
//    }
}
