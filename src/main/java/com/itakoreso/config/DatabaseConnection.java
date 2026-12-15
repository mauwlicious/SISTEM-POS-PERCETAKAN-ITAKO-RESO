package com.itakoreso.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {
        String url = String.format("jdbc:postgresql://%s:%s/%s",
                ConfigManager.getHost(),
                ConfigManager.getPort(),
                ConfigManager.getDbName());
        return DriverManager.getConnection(url, ConfigManager.getUser(), ConfigManager.getPassword());
    }

    public static boolean testConnection(String host, String port, String dbName, String user, String password) {
        String url = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}