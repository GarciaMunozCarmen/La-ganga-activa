package com.lagangaactiva.testGenerate;

import java.sql.*;

public class DatabaseService {

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/testgenerator";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "Admin1234";

    public static void createTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS generated_tests (
                    id SERIAL PRIMARY KEY,
                    controller_name VARCHAR(255),
                    controller_code TEXT,
                    generated_test TEXT,
                    compile_attempts INT DEFAULT 1,
                    created_at TIMESTAMP DEFAULT NOW()
                )
                """;
        try {
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection(
                    DB_URL, DB_USER, DB_PASSWORD);
            Statement stmt = conn.createStatement();
            stmt.execute(sql);
            System.out.println("TABLE OK");
        } catch (Exception e) {
            System.out.println("DB ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void saveTest(String controllerName, String controllerCode, String generatedTest, int attempts) {
        String sql = """
                INSERT INTO generated_tests
                (controller_name, controller_code, generated_test, compile_attempts)
                VALUES (?, ?, ?, ?)
                """;
        try {
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection(
                    DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, controllerName);
            stmt.setString(2, controllerCode);
            stmt.setString(3, generatedTest);
            stmt.setInt(4, attempts);
            stmt.executeUpdate();
            System.out.println("SAVED TO DB OK: " + controllerName);
        } catch (Exception e) {
            System.out.println("DB SAVE ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static String findSimilarTest(String controllerName) {
        String sql = """
                SELECT generated_test FROM generated_tests
                WHERE controller_name LIKE ?
                ORDER BY created_at DESC LIMIT 1
                """;
        try {
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection(
                    DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + controllerName + "%");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("generated_test");
        } catch (Exception e) {
            System.out.println("DB FIND ERROR: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}