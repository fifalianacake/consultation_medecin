package com.consultation.medecin.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {

    private static final String URL = AppConfig.get("db.url",
            "jdbc:postgresql://localhost:5432/consultation_medecin");
    private static final String USER = AppConfig.get("db.username", "postgres");
    private static final String PASSWORD = AppConfig.get("db.password", "DB_PASSWORD", "postgres");

    static {
        try {
            // Tomcat's WEB-INF/lib class loader is not seen by DriverManager's service loading
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
