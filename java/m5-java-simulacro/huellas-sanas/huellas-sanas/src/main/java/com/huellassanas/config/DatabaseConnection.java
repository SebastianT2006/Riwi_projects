package com.huellassanas.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase de configuración de conexión a la base de datos.
 * Implementa el patrón Singleton para reutilizar la conexión.
 * Lee las credenciales desde database.properties para soportar
 * MySQL y PostgreSQL sin cambiar el código fuente.
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    // Constructor privado: nadie puede instanciar esta clase desde afuera
    private DatabaseConnection() {
        try {
            Properties props = loadProperties();

            String driver = props.getProperty("db.driver");
            String url    = props.getProperty("db.url");
            String user   = props.getProperty("db.user");
            String pass   = props.getProperty("db.password");

            // Cargar el driver dinámicamente (MySQL o PostgreSQL según properties)
            Class.forName(driver);
            this.connection = DriverManager.getConnection(url, user, pass);

            System.out.println("[DB] Conexión establecida con: " + url);

        } catch (ClassNotFoundException e) {
            throw new RuntimeException("[DB] Driver no encontrado. Verifica el pom.xml y database.properties", e);
        } catch (SQLException e) {
            throw new RuntimeException("[DB] Error al conectar con la base de datos: " + e.getMessage(), e);
        }
    }

    /**
     * Retorna la única instancia de la conexión (Singleton).
     * Si la conexión está cerrada o es nula, la recrea.
     */
    public static DatabaseConnection getInstance() {
        try {
            if (instance == null || instance.connection.isClosed()) {
                instance = new DatabaseConnection();
            }
        } catch (SQLException e) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Retorna el objeto Connection listo para usar con JDBC.
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Lee el archivo database.properties desde el classpath (src/main/resources).
     */
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (is == null) {
                throw new RuntimeException("[DB] No se encontró database.properties en resources/");
            }
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("[DB] Error leyendo database.properties", e);
        }
        return props;
    }
}
