package org.taskapp.models;

public class Task {

    private int id;
    private int projectId;
    private String title;
    private String description;
    private String priority;
    private TaskStatus status;
    private User assignedUser;

    public void setAssignedUser(User user) { this.assignedUser = user; }
    public User getAssignedUser() { return assignedUser; }


    public Task(int id, int projectId, String title, String description, String priority, TaskStatus status) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
    }

    public Task(int projectId, String title, String description, String priority, TaskStatus status) {
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
    }

    public int getId() { return id; }
    public int getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setStatus(TaskStatus status) { this.status = status; }
}
