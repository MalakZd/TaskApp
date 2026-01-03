package org.taskapp.database;

import java.sql.*;

public class Database {

    private static final String URL = "jdbc:sqlite:data/taskapp.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initialize() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE,
                    password TEXT,
                    fullname TEXT,
                    email TEXT
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS projects (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    description TEXT
                );
            """);


            stmt.execute("""
                CREATE TABLE IF NOT EXISTS project_users (
                    user_id INTEGER NOT NULL,
                    project_id INTEGER NOT NULL,
                    PRIMARY KEY (user_id, project_id),
                    FOREIGN KEY(user_id) REFERENCES users(id),
                    FOREIGN KEY(project_id) REFERENCES projects(id)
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
                    assigned_user_id INTEGER,
                    FOREIGN KEY(project_id) REFERENCES projects(id),
                    FOREIGN KEY(assigned_user_id) REFERENCES users(id)
                );
            """);

            System.out.println("✔ Database initialized at data/taskapp.db");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
