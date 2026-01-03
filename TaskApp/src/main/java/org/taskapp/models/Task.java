package org.taskapp.models;

public class Task {

    private int id;
    private int projectId;
    private String title;
    private String description;
    private String priority;
    private TaskStatus status;
    private String customColumnName;

    // Constructeur complet (avec ID)
    public Task(int id, int projectId, String title, String description,
                String priority, TaskStatus status, String customColumnName) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.customColumnName = customColumnName;
    }

    // Constructeur pour nouvelle tâche (ID auto)
    public Task(int projectId, String title, String description,
                String priority, TaskStatus status, String customColumnName) {
        this(0, projectId, title, description, priority, status, customColumnName);
    }

    // Getters
    public int getId() { return id; }
    public int getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public String getCustomColumnName() { return customColumnName; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public void setCustomColumnName(String customColumnName) { this.customColumnName = customColumnName; }
}
