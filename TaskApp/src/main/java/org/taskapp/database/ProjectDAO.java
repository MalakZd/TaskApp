package org.taskapp.database;

import org.taskapp.models.Project;
import java.sql.*;
import java.util.*;

public class ProjectDAO {

    public static void insert(Project project) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO projects(name, description, user_id) VALUES (?, ?, ?)"
             )) {

            stmt.setString(1, project.getName());
            stmt.setString(2, project.getDescription());
            stmt.setInt(3, project.getUserId());
            stmt.executeUpdate();

            System.out.println("Projet créé pour userId=" + project.getUserId());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }




//    public static List<Project> findAll() {
//        List<Project> list = new ArrayList<>();
//        String sql = "SELECT * FROM projects";
//        try (Connection c = Database.getConnection();
//             Statement st = c.createStatement();
//             ResultSet rs = st.executeQuery(sql)) {
//
//            while (rs.next()) {
//                list.add(new Project(
//                        rs.getInt("id"),
//                        rs.getString("name"),
//                        rs.getString("description")
//                ));
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return list;
//    }

    public static List<Project> findByUser(int userId) {
        List<Project> projects = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM projects WHERE user_id = ?"
             )) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while(rs.next()) {
                projects.add(new Project(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("user_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projects;
    }


    public static void delete(int id) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM projects WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
