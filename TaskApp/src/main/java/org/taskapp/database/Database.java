package org.taskapp.database;

import java.sql.*;

public class Database {

    private static final String URL = "jdbc:sqlite:taskapp.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initialize() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS projects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    description TEXT
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    project_id INTEGER,
                    title TEXT,
                    description TEXT,
                    priority TEXT,
                    status TEXT,
                    FOREIGN KEY(project_id) REFERENCES projects(id)
                );
            """);

            System.out.println("✔ Database initialized");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
