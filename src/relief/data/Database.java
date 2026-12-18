package relief.data;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {

    private final String url;

    public Database(Path file) {
        if (file == null) throw new IllegalArgumentException("Database path is required.");
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
    }

    public Connection open() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
            s.execute("PRAGMA busy_timeout = 3000");
        }
        return c;
    }

    public void execute(String... statements) {
        try (Connection c = open(); Statement s = c.createStatement()) {
            for (String sql : statements) s.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Database setup failed: " + e.getMessage(), e);
        }
    }

    public void addColumnIfMissing(String table, String column, String definition) {
        try (Connection c = open(); Statement s = c.createStatement()) {
            boolean found = false;
            try (ResultSet r = s.executeQuery("PRAGMA table_info(" + table + ")")) {
                while (r.next()) if (column.equalsIgnoreCase(r.getString("name"))) found = true;
            }
            if (!found) s.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        } catch (SQLException e) {
            throw new IllegalStateException("Database migration failed: " + e.getMessage(), e);
        }
    }

    public static String csv(Iterable<? extends Enum<?>> values) {
        StringBuilder b = new StringBuilder();
        for (Enum<?> v : values) { if (b.length() > 0) b.append(','); b.append(v.name()); }
        return b.toString();
    }
}
