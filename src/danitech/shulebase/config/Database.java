package danitech.shulebase.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

/**
 * Central PostgreSQL database connection provider targeting the {@code shulebase} database.
 */
public final class Database {
    private static final Properties PROPS = loadProperties();

    private Database() {}

    private static Properties loadProperties() {
        Properties props = new Properties();
        List<Path> candidates = List.of(
                Path.of("config", "db.properties"),
                Path.of("config", "db", "properties", "example"),
                Path.of("config", "db.properties.example")
        );
        for (Path configPath : candidates) {
            if (Files.exists(configPath)) {
                try (InputStream in = Files.newInputStream(configPath)) {
                    props.load(in);
                    break;
                } catch (IOException e) {
                    throw new RuntimeException("Failed to load database config: " + configPath, e);
                }
            }
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        String host = setting("db.host", "DB_HOST", "127.0.0.1");
        String port = setting("db.port", "DB_PORT", "5432");
        String dbName = setting("db.name", "DB_NAME", "shulebase");
        String user = setting("db.user", "DB_USER", "postgres");
        String password = setting("db.password", "DB_PASSWORD", "");
        if (password.isBlank()) {
            throw new SQLException("Database password is not configured. Set db.password or DB_PASSWORD.");
        }

        String url = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);
        return DriverManager.getConnection(url, user, password);
    }

    public static String getDatabaseName() {
        return setting("db.name", "DB_NAME", "shulebase");
    }

    private static String setting(String property, String environmentVariable, String defaultValue) {
        String environmentValue = System.getenv(environmentVariable);
        if (environmentValue != null) {
            return environmentValue;
        }
        return PROPS.getProperty(property, defaultValue);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
