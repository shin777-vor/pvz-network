package kz.pvz.config;

import kz.pvz.exception.DataAccessException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static DatabaseConnection instance;
    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            Properties props = new Properties();
            Path local = Path.of("db.local.properties");
            if (!Files.exists(local) && System.getenv("LOCALAPPDATA") != null) {
                local = Path.of(System.getenv("LOCALAPPDATA"), "PvzNetwork", "db.properties");
            }
            try (InputStream in = Files.exists(local) ? Files.newInputStream(local)
                    : DatabaseConnection.class.getResourceAsStream("/db.properties")) {
                if (in == null) throw new IOException("Нет db.properties");
                props.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось прочитать настройки MySQL.", e);
            }
            var env = System.getenv();
            instance = new DatabaseConnection(
                    env.getOrDefault("PVZ_DB_URL", props.getProperty("db.url")),
                    env.getOrDefault("PVZ_DB_USER", props.getProperty("db.user")),
                    env.getOrDefault("PVZ_DB_PASSWORD", props.getProperty("db.password")));
        }
        return instance;
    }

    public Connection getConnection() throws DataAccessException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Нет подключение сервера и настройки базы.", e);
        }
    }
}
