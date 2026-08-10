package com.hotelnova.db;

import com.hotelnova.config.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Thread-safe singleton for JDBC connection management.
 * Each call to getConnection() returns a fresh connection
 * (suitable for single-user desktop apps; replace with a
 * connection pool like HikariCP for multi-user environments).
 */
public class ConnectionManager {

    private static ConnectionManager instance;
    private final AppConfig config = AppConfig.getInstance();

    private ConnectionManager() {
        try {
            Class.forName(config.getDbDriver());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC driver not found: " + config.getDbDriver(), e);
        }
    }

    public static ConnectionManager getInstance() {
        if (instance == null) {
            synchronized (ConnectionManager.class) {
                if (instance == null) instance = new ConnectionManager();
            }
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getDbUrl(),
                config.getDbUser(),
                config.getDbPassword());
    }
}
