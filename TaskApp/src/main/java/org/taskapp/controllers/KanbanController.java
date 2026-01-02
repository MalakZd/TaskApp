package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import org.taskapp.database.TaskDAO;
import org.taskapp.models.*;

import java.util.List;
import java.util.stream.Collectors;

public class KanbanController {

    @FXML private VBox todoColumn;
    @FXML private VBox inProgressColumn;
    @FXML private VBox doneColumn;
    @FXML private VBox toValidateColumn;
    @FXML private HBox columnsContainer;

    @FXML private Label projectTitle;
    @FXML private Button addTaskBtn;
    @FXML private Button addColumnBtn;

    @FXML private ComboBox<String> priorityFilterBox;
    @FXML private TextField searchField;

    private int projectId;


    @FXML
    private void initialize() {
        // Setup drag & drop
        setupDrop(todoColumn, TaskStatus.TODO);
        setupDrop(inProgressColumn, TaskStatus.IN_PROGRESS);
        setupDrop(doneColumn, TaskStatus.DONE);
        setupDrop(toValidateColumn, TaskStatus.TO_VALIDATE);

        addTaskBtn.setOnAction(e -> showAddTaskDialog());
        addColumnBtn.setOnAction(e -> showAddColumnDialog());

        // FILTRES
        priorityFilterBox.getItems().addAll("Tout", "Haute", "Moyenne", "Basse");
        priorityFilterBox.setValue("Tout");
        priorityFilterBox.setOnAction(e -> loadTasks());

        searchField.textProperty().addListener((obs, oldText, newText) -> loadTasks());
    }

    public void setProject(int id, String name) {
        this.projectId = id;
        projectTitle.setText(name);
        loadTasks();
    }
    //test commit 2

    private void loadTasks() {
        clearColumn(todoColumn);
        clearColumn(inProgressColumn);
        clearColumn(doneColumn);
        clearColumn(toValidateColumn);

        List<Task> tasks = TaskDAO.findByProject(projectId);

        String selectedPriority = priorityFilterBox.getValue();
        String keyword = searchField.getText().toLowerCase();

        tasks = tasks.stream().filter(t -> {
            boolean priorityMatch = selectedPriority.equals("Tout") || t.getPriority().equalsIgnoreCase(selectedPriority);
            boolean keywordMatch = t.getTitle().toLowerCase().contains(keyword) || t.getDescription().toLowerCase().contains(keyword);
            return priorityMatch && keywordMatch;
        }).collect(Collectors.toList());

        if (tasks.isEmpty()) {
            TaskDAO.insert(new Task(projectId, "Tâche par défaut - À Faire", "Description", "Normal", TaskStatus.TODO));
            TaskDAO.insert(new Task(projectId, "Tâche par défaut - En Cours", "Description", "Normal", TaskStatus.IN_PROGRESS));
            TaskDAO.insert(new Task(projectId, "Tâche par défaut - Terminé", "Description", "Normal", TaskStatus.DONE));
            TaskDAO.insert(new Task(projectId, "Tâche par défaut - À Valider", "Description", "Normal", TaskStatus.TO_VALIDATE));
            tasks = TaskDAO.findByProject(projectId);
        }

        for (Task t : tasks) {
            VBox card = createCard(t);
            switch (t.getStatus()) {
                case TODO -> todoColumn.getChildren().add(card);
                case IN_PROGRESS -> inProgressColumn.getChildren().add(card);
                case DONE -> doneColumn.getChildren().add(card);
                case TO_VALIDATE -> toValidateColumn.getChildren().add(card);
            }
        }
    }

    private void clearColumn(VBox column) {
        if (column.getChildren().size() > 1)
            column.getChildren().remove(1, column.getChildren().size());
    }

    private VBox createCard(Task task) {
        VBox card = new VBox();
        card.getStyleClass().add("task-card");

        Label title = new Label(task.getTitle());
        title.getStyleClass().add("task-card-title");

        Label priority = new Label(task.getPriority());
        priority.getStyleClass().add("task-priority");

        HBox top = new HBox(title, priority);
        top.setSpacing(10);
        top.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(top);

        // CLICK pour afficher détails
        card.setOnMouseClicked(e -> showTaskDetails(task));

        // Drag & Drop
        card.setOnDragDetected(e -> {
            Dragboard db = card.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent cc = new ClipboardContent();
            cc.putString(String.valueOf(task.getId()));
            db.setContent(cc);
            e.consume();
        });

        // Style priorité
        priority.getStyleClass().add(
                switch (task.getPriority().toLowerCase()) {
                    case "haute" -> "priority-high";
                    case "moyenne" -> "priority-medium";
                    default -> "priority-low";
                }
        );

        return card;
    }

    private void setupDrop(VBox col, TaskStatus status) {
        col.setOnDragOver(e -> {
            if (e.getGestureSource() != col) e.acceptTransferModes(TransferMode.MOVE);
            e.consume();
        });

        col.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            if (db.hasString()) {
                int id = Integer.parseInt(db.getString());
                if (status != null) TaskDAO.updateStatus(id, status);
                loadTasks();
                e.setDropCompleted(true);
            } else {
                e.setDropCompleted(false);
            }
            e.consume();
        });
    }

    private void showAddColumnDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvelle colonne");
        dialog.setHeaderText("Entrez le nom de la nouvelle colonne :");
        dialog.setContentText("Nom :");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                VBox newColumn = new VBox();
                newColumn.setSpacing(10);
                newColumn.setAlignment(Pos.TOP_CENTER);
                newColumn.setStyle("-fx-background-color: #f3f4f6; -fx-background-radius: 12; -fx-padding: 15;");

                Label label = new Label(name);
                label.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #374151;");
                newColumn.getChildren().add(label);

                columnsContainer.getChildren().add(newColumn);
                setupDrop(newColumn, null);
            }
        });
    }

    private void showAddTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Ajouter une tâche");

        ButtonType addButton = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField titleField = new TextField();
        titleField.setPromptText("Titre");

        TextArea descField = new TextArea();
        descField.setPromptText("Description");
        descField.setPrefRowCount(3);

        ComboBox<TaskStatus> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(TaskStatus.values());
        statusBox.setValue(TaskStatus.TODO);

        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Haute", "Moyenne", "Basse");
        priorityBox.setValue("Moyenne");

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Statut:"), 0, 2);
        grid.add(statusBox, 1, 2);
        grid.add(new Label("Priorité:"), 0, 3);
        grid.add(priorityBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButton) {
                return new Task(projectId, titleField.getText(), descField.getText(),
                        priorityBox.getValue(), statusBox.getValue());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(task -> {
            TaskDAO.insert(task);
            loadTasks();
        });
    }

    // Popup pour afficher les infos de la tâche
    private void showTaskDetails(Task task) {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Détails de la tâche");

        ButtonType saveBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        ButtonType deleteBtn = new ButtonType("Supprimer", ButtonBar.ButtonData.LEFT);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, deleteBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField titleField = new TextField(task.getTitle());
        TextArea descField = new TextArea(task.getDescription());
        descField.setPrefRowCount(4);

        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Haute", "Moyenne", "Basse");
        priorityBox.setValue(task.getPriority());

        ComboBox<TaskStatus> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(TaskStatus.values());
        statusBox.setValue(task.getStatus());

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Priorité:"), 0, 2);
        grid.add(priorityBox, 1, 2);
        grid.add(new Label("Statut:"), 0, 3);
        grid.add(statusBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(btn -> {

            // 🔹 UPDATE
            if (btn == saveBtn) {
                task.setTitle(titleField.getText());
                task.setDescription(descField.getText());
                task.setPriority(priorityBox.getValue());
                task.setStatus(statusBox.getValue());

                TaskDAO.update(task);
                loadTasks();
            }

            // 🔹 DELETE
            if (btn == deleteBtn) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirmation");
                confirm.setHeaderText("Supprimer cette tâche ?");
                confirm.setContentText("Cette action est irréversible.");

                confirm.showAndWait().ifPresent(r -> {
                    if (r == ButtonType.OK) {
                        TaskDAO.delete(task.getId());
                        loadTasks();
                    }
                });
            }
        });
    }

}
