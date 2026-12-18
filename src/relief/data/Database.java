package relief.data;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;

public class Database {
    private String url;

    public Database(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Database path is required.");
        }
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
    }

    public Connection open() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 3000");
        }
        return connection;
    }

    public void execute(String... statements) {
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database setup failed: " + e.getMessage(), e);
        }
    }

    public void addColumnIfMissing(String table, String column, String definition) {
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            boolean found = false;
            try (ResultSet result = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
                while (result.next()) {
                    if (column.equalsIgnoreCase(result.getString("name"))) {
                        found = true;
                    }
                }
            }
            if (!found) {
                statement.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database migration failed: " + e.getMessage(), e);
        }
    }

    public static String csv(Set<?> values) {
        StringBuilder text = new StringBuilder();
        for (Object value : values) {
            if (text.length() > 0) {
                text.append(",");
            }
            text.append(value);
        }
        return text.toString();
    }
}
