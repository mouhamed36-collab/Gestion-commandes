package com.gestion.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DatabaseConnection {
    private static final Properties PROPERTIES = loadProperties();
    private static final Object SCHEMA_LOCK = new Object();
    private static volatile String initializedDatabaseUrl;

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = databaseUrl();
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException exception) {
            throw new SQLException("Le pilote JDBC SQLite est introuvable.", exception);
        }

        Connection connection = DriverManager.getConnection(url);
        try {
            enableForeignKeys(connection);
            initializeSchema(connection, url);
            return connection;
        } catch (SQLException | RuntimeException exception) {
            try {
                connection.close();
            } catch (SQLException closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection ignored = getConnection()) {
            // Opening the connection creates the SQLite file and initializes its schema.
        }
    }

    private static String databaseUrl() {
        String environmentValue = System.getenv("DB_URL");
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        String propertyValue = PROPERTIES.getProperty("db.url");
        if (propertyValue == null || propertyValue.isBlank()) {
            return "jdbc:sqlite:gestion_commandes.db";
        }
        return propertyValue;
    }

    private static void enableForeignKeys(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            try (ResultSet result = statement.executeQuery("PRAGMA foreign_keys")) {
                if (!result.next() || result.getInt(1) != 1) {
                    throw new SQLException("Impossible d'activer les clés étrangères SQLite.");
                }
            }
        }
    }

    private static void initializeSchema(Connection connection, String url) throws SQLException {
        if (url.equals(initializedDatabaseUrl)) {
            return;
        }

        synchronized (SCHEMA_LOCK) {
            if (url.equals(initializedDatabaseUrl)) {
                return;
            }
            try (InputStream input = DatabaseConnection.class.getClassLoader()
                    .getResourceAsStream("database/schema.sql")) {
                if (input == null) {
                    throw new SQLException("Le schéma database/schema.sql est absent du classpath.");
                }
                String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8);
                try (Statement statement = connection.createStatement()) {
                    for (String sql : schema.split(";")) {
                        if (!sql.isBlank()) {
                            statement.execute(sql.trim());
                        }
                    }
                }
                initializedDatabaseUrl = url;
            } catch (IOException exception) {
                throw new SQLException("Impossible de lire le schéma SQLite.", exception);
            }
        }
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException exception) {
            throw new ExceptionInInitializerError("Impossible de lire application.properties");
        }
        return properties;
    }
}