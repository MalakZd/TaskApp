package org.taskapp.database;

import org.taskapp.models.Project;
import org.taskapp.models.User;
import java.sql.*;
import java.util.*;

public class ProjectDAO {

//    public static void insert(Project project) {
//        try (Connection conn = Database.getConnection();
//             PreparedStatement stmt = conn.prepareStatement(
//                     "INSERT INTO projects(name, description, user_id) VALUES (?, ?, ?)"
//             )) {
//
//            stmt.setString(1, project.getName());
//            stmt.setString(2, project.getDescription());
//            stmt.setInt(3, project.getUserId());
//            stmt.executeUpdate();
//
//            System.out.println("Projet créé pour userId=" + project.getUserId());
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }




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

        String sql = """
        SELECT p.*
        FROM projects p
        JOIN project_users pu ON p.id = pu.project_id
        WHERE pu.user_id = ?
    """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                projects.add(new Project(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return projects;
    }


    public static List<User> findMembers(int projectId) {
        List<User> users = new ArrayList<>();

        String sql = """
            SELECT u.*
            FROM users u
            JOIN project_users pu ON u.id = pu.user_id
            WHERE pu.project_id = ?
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("fullname"),
                        rs.getString("email")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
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
    public static void createProject(Project project, int ownerId) {
        String insertProject = "INSERT INTO projects(name, description) VALUES(?, ?)";
        String linkUser = "INSERT INTO project_users(user_id, project_id) VALUES(?, ?)";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement ps = conn.prepareStatement(insertProject, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, project.getName());
            ps.setString(2, project.getDescription());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int projectId = rs.getInt(1);

                PreparedStatement link = conn.prepareStatement(linkUser);
                link.setInt(1, ownerId);
                link.setInt(2, projectId);
                link.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void addUserToProject(int userId, int projectId) {
        String sql = "INSERT OR IGNORE INTO project_users(user_id, project_id) VALUES(?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, projectId);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
