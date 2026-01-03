package org.taskapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import org.taskapp.database.TaskDAO;
import org.taskapp.database.ProjectDAO;
import org.taskapp.models.*;

import java.util.List;
import java.util.stream.Collectors;

public class KanbanController {

    @FXML private HBox columnsContainer;
    @FXML private Label projectTitle;
    @FXML private ComboBox<String> priorityFilterBox;
    @FXML private TextField searchField;
    @FXML private Button addColumnBtn;
    @FXML private FlowPane membersContainer;

    @FXML
    private VBox todoColumn, inProgressColumn, doneColumn, toValidateColumn;
    private int projectId;

    @FXML
    public void initialize() {
        priorityFilterBox.getItems().addAll("Tout","Haute","Moyenne","Basse");
        priorityFilterBox.setValue("Tout");
        priorityFilterBox.setOnAction(e -> loadTasks());

        searchField.textProperty().addListener((a,b,c) -> loadTasks());

        addColumnBtn.setOnAction(e -> showAddColumnDialog());
    }

    public void setProject(int id, String name) {
        this.projectId = id;
        projectTitle.setText(name);

        columnsContainer.getChildren().clear();

        // Colonnes standard
        todoColumn = createColumn("À Faire", TaskStatus.TODO, "#eef2ff");
        inProgressColumn = createColumn("En Cours", TaskStatus.IN_PROGRESS, "#fff7ed");
        doneColumn = createColumn("Terminé", TaskStatus.DONE, "#ecfdf5");
        toValidateColumn = createColumn("À Valider", TaskStatus.TO_VALIDATE, "#fff0f6");

        columnsContainer.getChildren().addAll(todoColumn, inProgressColumn, doneColumn, toValidateColumn);

        loadTasks();
        loadProjectMembers();
    }

    private VBox createColumn(String title, TaskStatus status, String color) {
        VBox col = new VBox(10);
        col.setAlignment(Pos.TOP_CENTER);
        col.setStyle("-fx-background-color:" + color + "; -fx-padding:15; -fx-background-radius:14;");
        col.setUserData(title.trim());

        Label label = new Label(title);
        label.setStyle("-fx-font-weight:bold; -fx-text-fill:black;");

        Button addBtn = new Button("➕");
        addBtn.setOnAction(e -> showAddTaskDialog(status, null));

        HBox header = new HBox(label, addBtn);
        header.setAlignment(Pos.CENTER);
        header.setSpacing(10);

        col.getChildren().add(header);
        setupDrop(col, status);
        return col;
    }

    private VBox createCustomColumn(String title) {
        VBox col = new VBox(10);
        col.setAlignment(Pos.TOP_CENTER);
        col.setStyle("-fx-background-color:#f3f4f6; -fx-padding:15; -fx-background-radius:14;");
        col.setUserData(title.trim());

        Label label = new Label(title);
        label.setStyle("-fx-font-weight:bold; -fx-text-fill:black;");

        Button addBtn = new Button("➕");
        addBtn.getStyleClass().add("button");
        addBtn.setOnAction(e -> showAddTaskDialog(null, title.trim()));

        HBox header = new HBox(label, addBtn);
        header.setAlignment(Pos.CENTER);
        header.setSpacing(10);

        col.getChildren().add(header);
        setupDrop(col, null);
        return col;
    }

    private void showAddColumnDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvelle colonne");
        dialog.setHeaderText("Créer une nouvelle colonne");
        dialog.setContentText("Nom de la colonne :");

        dialog.showAndWait().ifPresent(name -> {
            if(name.isBlank()) return;
            VBox col = createCustomColumn(name);
            columnsContainer.getChildren().add(col);
        });
    }

    private void loadTasks() {
        clearColumn(todoColumn);
        clearColumn(inProgressColumn);
        clearColumn(doneColumn);
        clearColumn(toValidateColumn);

        for(var node : columnsContainer.getChildren()) {
            if(node instanceof VBox col && col.getUserData() instanceof String) clearColumn(col);
        }

        List<Task> tasks = TaskDAO.findByProject(projectId);

        String filter = priorityFilterBox.getValue();
        String keyword = searchField.getText().toLowerCase();

        tasks = tasks.stream().filter(t ->
                (filter.equals("Tout") || t.getPriority().equalsIgnoreCase(filter)) &&
                        (t.getTitle().toLowerCase().contains(keyword) || t.getDescription().toLowerCase().contains(keyword))
        ).collect(Collectors.toList());

        for(Task t : tasks) {
            VBox card = createCard(t);

            if(t.getCustomColumnName() != null && !t.getCustomColumnName().isBlank()) {
                boolean added = false;
                for(var node : columnsContainer.getChildren()) {
                    if(node instanceof VBox col && t.getCustomColumnName().equals(col.getUserData())) {
                        col.getChildren().add(card);
                        added = true;
                        break;
                    }
                }
                if(!added) todoColumn.getChildren().add(card);
            } else {
                switch(t.getStatus()) {
                    case TODO -> todoColumn.getChildren().add(card);
                    case IN_PROGRESS -> inProgressColumn.getChildren().add(card);
                    case DONE -> doneColumn.getChildren().add(card);
                    case TO_VALIDATE -> toValidateColumn.getChildren().add(card);
                }
            }
        }
    }

    private void clearColumn(VBox col) {
        if(col.getChildren().size() > 1) col.getChildren().remove(1, col.getChildren().size());
    }

    private VBox createCard(Task task) {
        VBox card = new VBox(6);
        card.getStyleClass().add("task-card");

        Label title = new Label(task.getTitle());
        title.setStyle("-fx-text-fill:black; -fx-font-weight:bold;");

        Label priority = new Label(task.getPriority());
        priority.getStyleClass().add("task-priority");
        switch(task.getPriority().toLowerCase()) {
            case "haute" -> priority.getStyleClass().add("priority-high");
            case "moyenne" -> priority.getStyleClass().add("priority-medium");
            default -> priority.getStyleClass().add("priority-low");
        }

        HBox top = new HBox(title, priority);
        top.setSpacing(10);
        top.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(top);

        card.setOnMouseClicked(e -> showTaskPopup(task));

        // Drag & Drop avec animation fluide
        card.setOnMousePressed(e -> card.setScaleX(1.05));
        card.setOnMouseReleased(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        card.setOnDragDetected(e -> {
            Dragboard db = card.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent cc = new ClipboardContent();
            cc.putString(String.valueOf(task.getId()));
            db.setContent(cc);
            e.consume();
        });

        return card;
    }

    private void showTaskPopup(Task task) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Tâche");

        ButtonType saveBtn = new ButtonType("Modifier", ButtonBar.ButtonData.OK_DONE);
        ButtonType deleteBtn = new ButtonType("Supprimer", ButtonBar.ButtonData.NO);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, deleteBtn, ButtonType.CANCEL);

        TextField title = new TextField(task.getTitle());
        TextArea desc = new TextArea(task.getDescription());
        ComboBox<String> priority = new ComboBox<>();
        priority.getItems().addAll("Haute","Moyenne","Basse");
        priority.setValue(task.getPriority());

        GridPane grid = new GridPane();
        grid.setVgap(10); grid.setHgap(10);
        grid.add(new Label("Titre"),0,0); grid.add(title,1,0);
        grid.add(new Label("Description"),0,1); grid.add(desc,1,1);
        grid.add(new Label("Priorité"),0,2); grid.add(priority,1,2);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if(btn == saveBtn) {
                task.setTitle(title.getText());
                task.setDescription(desc.getText());
                task.setPriority(priority.getValue());
                TaskDAO.update(task);
                loadTasks();
            } else if(btn == deleteBtn) {
                TaskDAO.delete(task.getId());
                loadTasks();
            }
            return null;
        });
        dialog.showAndWait();
    }

    private void showAddTaskDialog(TaskStatus status, String customColumnName) {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle tâche");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType addBtnType = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtnType, ButtonType.CANCEL);

        TextField titleField = new TextField();
        TextArea descField = new TextArea();
        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Haute","Moyenne","Basse");
        priorityBox.setValue("Moyenne");

        GridPane grid = new GridPane();
        grid.setVgap(10); grid.setHgap(10);
        grid.add(new Label("Titre"),0,0); grid.add(titleField,1,0);
        grid.add(new Label("Description"),0,1); grid.add(descField,1,1);
        grid.add(new Label("Priorité"),0,2); grid.add(priorityBox,1,2);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if(btn == addBtnType) {
                String title = titleField.getText().trim();
                if(title.isEmpty()) {
                    new Alert(Alert.AlertType.ERROR, "Le titre ne peut pas être vide !").showAndWait();
                    return null;
                }
                TaskStatus finalStatus = status != null ? status : TaskStatus.TODO;
                return new Task(projectId, title, descField.getText().trim(), priorityBox.getValue(), finalStatus, customColumnName);
            }
            return null;
        });

        dialog.showAndWait().ifPresent(task -> {
            TaskDAO.insert(task);
            loadTasks();
        });
    }

    private void setupDrop(VBox col, TaskStatus status) {
        col.setOnDragOver(e -> e.acceptTransferModes(TransferMode.MOVE));
        col.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            if(db.hasString()) {
                int taskId = Integer.parseInt(db.getString());
                Task task = TaskDAO.findById(taskId);
                if(task != null) {
                    if(status != null) {
                        task.setStatus(status);
                        task.setCustomColumnName(null);
                    } else if(col.getUserData() instanceof String name) {
                        task.setCustomColumnName(name);
                        task.setStatus(TaskStatus.TODO);
                    }
                    TaskDAO.update(task);
                    loadTasks();
                }
            }
            e.setDropCompleted(true);
        });
    }

    private void loadProjectMembers() {
        membersContainer.getChildren().clear();

        List<User> members = ProjectDAO.findMembers(projectId);

        if(members.isEmpty()) {
            Label none = new Label("Aucun membre pour ce projet");
            none.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12;");
            membersContainer.getChildren().add(none);
            return;
        }

        for (User u : members) {
            HBox userBox = new HBox(5);
            userBox.setAlignment(Pos.CENTER_LEFT);

            Label avatar = new Label("👤");
            avatar.setStyle("-fx-font-size: 14;");

            Label username = new Label(u.getFullname());
            username.setStyle("-fx-text-fill: #111827; -fx-font-size: 13;");

            userBox.getChildren().addAll(avatar, username);
            membersContainer.getChildren().add(userBox);
        }
    }
}
