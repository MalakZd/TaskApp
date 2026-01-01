package org.taskapp.models;

public class Project {
    private int userId;
    private int id;
    private String name;
    private String description;

    public Project(int id, String name, String description, int userId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.userId = userId;
    }

    public Project(String name, String description, int userId) {
        this.name = name;
        this.description = description;
        this.userId = userId;
    }


    public Project(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    // getter & setter
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}
