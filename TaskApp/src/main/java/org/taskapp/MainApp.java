package org.taskapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.taskapp.controllers.KanbanController;
import org.taskapp.controllers.HomeController;
import org.taskapp.database.Database;
import org.taskapp.models.User;


public class MainApp extends Application {

    private static Stage primaryStage;
    private static User currentUser;


    @Override
    public void start(Stage stage) throws Exception {
        Database.initialize();
        primaryStage = stage;
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
        Parent root = loader.load();
        primaryStage.setTitle("TaskApp - Connexion");
        primaryStage.setScene(new Scene(root, 400, 400));
        primaryStage.show();
    }

    public static void showHomePage() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/home.fxml"));
        Parent root = loader.load();

        HomeController controller = loader.getController();
        controller.setUser(currentUser);

        primaryStage.setTitle("TaskApp - Mes Projets");
        primaryStage.setScene(new Scene(root, 900, 600));
        primaryStage.show();
    }



    public static void showKanbanPage(int projectId, String projectName) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/kanban.fxml"));
            Parent root = loader.load();

            KanbanController controller = loader.getController();
            controller.setProject(projectId, projectName);

            Stage stage = new Stage();
            stage.setTitle("Kanban - " + projectName);
            stage.setScene(new Scene(root, 1000, 600));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showLoginPage() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/login.fxml"));
            Parent root = loader.load();

            primaryStage.setScene(new Scene(root, 400, 450)); // ⚠️ taille cohérente
            primaryStage.setTitle("Connexion");
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() throws Exception {
        currentUser = null;

        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/views/login.fxml")
        );
        Parent root = loader.load();

        primaryStage.setScene(new Scene(root, 400, 450));
        primaryStage.setTitle("Connexion");
        primaryStage.show();
    }



    public static void main(String[] args) {
        launch(args);
    }
}
