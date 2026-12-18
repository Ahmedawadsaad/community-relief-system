package relief.audit;

import relief.data.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AuditLog {
    private Database db;

    public AuditLog(Database db) {
        this.db = db;
        db.execute("CREATE TABLE IF NOT EXISTS audit_log (id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " at TEXT NOT NULL, actor TEXT NOT NULL, action TEXT NOT NULL, outcome TEXT NOT NULL)");
    }

    public void record(String actor, String action, String outcome) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO audit_log(at, actor, action, outcome) VALUES (?,?,?,?)")) {
            statement.setString(1, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            statement.setString(2, actor);
            statement.setString(3, action);
            statement.setString(4, outcome);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not write audit log: " + e.getMessage(), e);
        }
    }

    public List<AuditEntry> list() {
        List<AuditEntry> entries = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM audit_log ORDER BY id DESC")) {
            while (result.next()) {
                entries.add(new AuditEntry(result.getLong("id"), result.getString("at"), result.getString("actor"),
                    result.getString("action"), result.getString("outcome")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return entries;
    }
}
