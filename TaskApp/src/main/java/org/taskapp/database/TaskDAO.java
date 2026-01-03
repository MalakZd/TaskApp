package org.taskapp.database;

import org.taskapp.models.*;
import java.sql.*;
import java.util.*;

public class TaskDAO {

    public static void insert(Task t) {
        if(t.getTitle() == null || t.getTitle().isBlank()) {
            System.out.println("Impossible d'ajouter : titre vide !");
            return;
        }

        String sql = "INSERT INTO tasks(project_id, title, description, priority, status, custom_column_name) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, t.getProjectId());
            ps.setString(2, t.getTitle());
            ps.setString(3, t.getDescription());
            ps.setString(4, t.getPriority());
            ps.setString(5, t.getStatus().name());
            ps.setString(6, t.getCustomColumnName());
            ps.executeUpdate();
            System.out.println("Tâche insérée : " + t.getTitle());

            System.out.println("INSERT SQL: " + sql);
            System.out.println("ProjectId=" + t.getProjectId() + ", title=" + t.getTitle());
            ps.executeUpdate();
            System.out.println("Tâche insérée !");


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Task> findByProject(int projectId) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE project_id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Task(
                        rs.getInt("id"),
                        projectId,
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("priority"),
                        TaskStatus.valueOf(rs.getString("status")),
                        rs.getString("custom_column_name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Task findById(int id) {
        String sql = "SELECT * FROM tasks WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                return new Task(
                        rs.getInt("id"),
                        rs.getInt("project_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("priority"),
                        TaskStatus.valueOf(rs.getString("status")),
                        rs.getString("custom_column_name")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void update(Task t) {
        String sql = "UPDATE tasks SET title=?, description=?, priority=?, status=?, custom_column_name=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, t.getTitle());
            ps.setString(2, t.getDescription());
            ps.setString(3, t.getPriority());
            ps.setString(4, t.getStatus().name());
            ps.setString(5, t.getCustomColumnName());
            ps.setInt(6, t.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void delete(int id) {
        String sql = "DELETE FROM tasks WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateStatus(int id, TaskStatus status) {
        String sql = "UPDATE tasks SET status=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
