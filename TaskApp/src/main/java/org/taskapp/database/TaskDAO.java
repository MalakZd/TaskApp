package org.taskapp.database;

import org.taskapp.models.*;
import java.sql.*;
import java.util.*;

public class TaskDAO {

    public static void insert(Task t) {
        String sql = "INSERT INTO tasks(project_id, title, description, priority, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, t.getProjectId());
            ps.setString(2, t.getTitle());
            ps.setString(3, t.getDescription());
            ps.setString(4, t.getPriority());
            ps.setString(5, t.getStatus().name());
            ps.executeUpdate();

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
                        TaskStatus.valueOf(rs.getString("status"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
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

    // 🔹 UPDATE COMPLET
    public static void update(Task task) {
        String sql = "UPDATE tasks SET title=?, description=?, priority=?, status=? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getPriority());
            ps.setString(4, task.getStatus().name());
            ps.setInt(5, task.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 🔹 DELETE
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
}
