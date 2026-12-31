import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String DEFAULT_URL = "jdbc:mysql://127.0.0.1:3306/VehicleServiceCenter";
    private static final String DEFAULT_USER = "root";
    private static final Properties PROPERTIES = loadProperties();

    private static Properties loadProperties() {
        Properties props = new Properties();
        File configFile = findConfigFile();
        if (configFile != null) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                props.load(fis);
            } catch (IOException e) {
                System.err.println("Warning: Could not read " + configFile.getAbsolutePath() + ": " + e.getMessage());
            }
        }
        return props;
    }

    private static File findConfigFile() {
        File[] candidates = {
            new File("db.properties"),
            new File("../db.properties")
        };
        for (File candidate : candidates) {
            if (candidate.isFile()) {
                return candidate;
            }
        }
        try {
            File codeLocation = new File(
                DBConnection.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            );
            File baseDir = codeLocation.isFile() ? codeLocation.getParentFile() : codeLocation;
            if (baseDir != null) {
                File inBase = new File(baseDir, "db.properties");
                if (inBase.isFile()) {
                    return inBase;
                }
                File inParent = new File(baseDir.getParentFile(), "db.properties");
                if (baseDir.getParentFile() != null && inParent.isFile()) {
                    return inParent;
                }
            }
        } catch (Exception ignored) {
            // Fall through to null if location cannot be resolved
        }
        return null;
    }

    public static String getProperty(String key, String defaultValue) {
        String envKey = "VSCMS_" + key.toUpperCase().replace('.', '_');
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        String propValue = PROPERTIES.getProperty(key);
        if (propValue != null && !propValue.isBlank()) {
            return propValue.trim();
        }
        return defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        String url = getProperty("db.url", DEFAULT_URL);
        String user = getProperty("db.user", DEFAULT_USER);
        String password = getProperty("db.password", null);

        if (password == null || password.isBlank()) {
            throw new SQLException(
                "Database password is not configured. Copy db.properties.example to db.properties "
                + "or set the VSCMS_DB_PASSWORD environment variable."
            );
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j JAR to the classpath.", e);
        }

        return DriverManager.getConnection(url, user, password);
    }

    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Database Connected Successfully!");
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
    }
}
