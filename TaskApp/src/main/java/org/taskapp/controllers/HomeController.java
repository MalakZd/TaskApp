package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.geometry.Pos;
import org.taskapp.MainApp;
import org.taskapp.database.ProjectDAO;
import org.taskapp.database.TaskDAO;
import org.taskapp.database.UserDAO;
import org.taskapp.models.Project;
import org.taskapp.models.Task;
import org.taskapp.models.User;
import org.taskapp.models.TaskStatus;

import java.util.ArrayList;
import java.util.List;

public class HomeController {

    @FXML private TilePane projectsTile;
    @FXML private Button addProjectBtn;
    @FXML private TextField searchField;
    @FXML private Label userLabel;

    @FXML private Button homeBtn, profileBtn, kanbanBtn; // Side bar buttons

    private User currentUser;
    private List<Project> projects = new ArrayList<>();

    public void setUser(User user) {
        this.currentUser = user;
        userLabel.setText("👤 " + user.getFullname());
        loadProjects();
    }

    @FXML
    public void initialize() {
        addProjectBtn.setOnAction(e -> showAddProjectDialog());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterProjects(newVal));

        // Side bar navigation
        homeBtn.setOnAction(e -> {
            try { MainApp.showHomePage(); } catch (Exception ex) { ex.printStackTrace(); }
        });

        kanbanBtn.setOnAction(e -> {
            if(!projects.isEmpty()) {
                Project p = projects.get(0); // premier projet
                MainApp.showKanbanPage(p.getId(), p.getName());
            }
        });
    }

    private void loadProjects() {
        if(currentUser != null) {
            projects = ProjectDAO.findByUser(currentUser.getId());
        } else {
            projects = new ArrayList<>();
        }
        refreshProjectView();
    }

    private void refreshProjectView() {
        projectsTile.getChildren().clear();
        for (Project p : projects) {
            projectsTile.getChildren().add(createProjectCard(p));
        }
    }

    private VBox createProjectCard(Project p) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 12; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8,0,0,2);");
        card.setPrefSize(220, 150);

        // Title
        Label title = new Label(p.getName());
        title.setFont(Font.font(16));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #111827;");
        title.setWrapText(true);

        // Progression globale
        double progress = calculateProjectProgress(p.getId());
        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setPrefWidth(180);
        progressBar.setStyle("-fx-accent: #3b82f6;"); // Bleu

        Label progressLabel = new Label((int)(progress*100) + "%");
        progressLabel.setStyle("-fx-font-size:12px; -fx-text-fill:#4b5563;");

        HBox progressBox = new HBox(5, progressBar, progressLabel);
        progressBox.setAlignment(Pos.CENTER);

        // Membres
        List<User> members = ProjectDAO.findMembers(p.getId());
        Label membersLabel = new Label(
                "👥 " + members.stream().map(User::getUsername)
                        .reduce((a,b)->a+", "+b)
                        .orElse("Aucun membre")
        );
        membersLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7280;");

        // Boutons actions
        HBox actions = new HBox(5);
        actions.setAlignment(Pos.CENTER);

        Button openBtn = new Button("🗂 Ouvrir");
        openBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-background-radius: 8;");
        openBtn.setOnAction(e -> MainApp.showKanbanPage(p.getId(), p.getName()));

        Button editBtn = new Button("✏");
        editBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-background-radius: 8;");
        editBtn.setOnAction(e -> showEditProjectDialog(p));

        Button deleteBtn = new Button("✖");
        deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 8;");
        deleteBtn.setOnAction(e -> {
            ProjectDAO.delete(p.getId());
            loadProjects();
        });

        Button addMemberBtn = new Button("➕ Membre");
        addMemberBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-background-radius: 8;");
        addMemberBtn.setOnAction(e -> showAddMemberDialog(p));

        actions.getChildren().addAll(addMemberBtn, openBtn, editBtn, deleteBtn);

        card.getChildren().addAll(title, progressBox, membersLabel, actions);
        return card;
    }

    private double calculateProjectProgress(int projectId) {
        List<Task> tasks = TaskDAO.findByProject(projectId);
        if(tasks.isEmpty()) return 0;
        long done = tasks.stream().filter(t -> t.getStatus() == TaskStatus.DONE).count();
        return (double) done / tasks.size();
    }

    private void showAddMemberDialog(Project project) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Ajouter un membre");
        dialog.setHeaderText("Ajouter un utilisateur au projet");
        dialog.setContentText("Nom d'utilisateur :");

        dialog.showAndWait().ifPresent(username -> {
            User user = UserDAO.findByUsername(username);
            if(user == null) {
                new Alert(Alert.AlertType.ERROR, "Utilisateur introuvable").show();
                return;
            }
            ProjectDAO.addUserToProject(user.getId(), project.getId());
            new Alert(Alert.AlertType.INFORMATION, "Utilisateur ajouté au projet !").show();
            loadProjects();
        });
    }

    private void showAddProjectDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouveau Projet");
        dialog.setHeaderText("Créer un nouveau projet");
        dialog.setContentText("Nom du projet :");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty() && currentUser != null) {
                ProjectDAO.createProject(new Project(name, ""), currentUser.getId());
                loadProjects();
            }
        });
    }

    private void showEditProjectDialog(Project p) {
        TextInputDialog dialog = new TextInputDialog(p.getName());
        dialog.setTitle("Modifier Projet");
        dialog.setHeaderText("Modifier le nom du projet");
        dialog.setContentText("Nom du projet :");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                p.setName(name);
                loadProjects();
            }
        });
    }

    private void filterProjects(String query) {
        projectsTile.getChildren().clear();
        for (Project p : projects) {
            if (p.getName().toLowerCase().contains(query.toLowerCase())) {
                projectsTile.getChildren().add(createProjectCard(p));
            }
        }
    }

    @FXML
    private void handleLogout() {
        try {
            MainApp.logout();
        } catch (Exception e) { e.printStackTrace(); }
    }
}
