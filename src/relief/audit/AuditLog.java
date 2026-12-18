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

    private final Database db;

    public AuditLog(Database db) {
        this.db = db;
        db.execute("CREATE TABLE IF NOT EXISTS audit_log (id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " at TEXT NOT NULL, actor TEXT NOT NULL, action TEXT NOT NULL, outcome TEXT NOT NULL)");
    }

    public void record(String actor, String action, String outcome) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO audit_log(at, actor, action, outcome) VALUES (?,?,?,?)")) {
            p.setString(1, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            p.setString(2, actor);
            p.setString(3, action);
            p.setString(4, outcome);
            p.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not write audit log: " + e.getMessage(), e);
        }
    }

    public List<AuditEntry> list() {
        List<AuditEntry> entries = new ArrayList<>();
        try (Connection c = db.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM audit_log ORDER BY id DESC")) {
            while (r.next()) {
                entries.add(new AuditEntry(r.getLong("id"), r.getString("at"), r.getString("actor"),
                    r.getString("action"), r.getString("outcome")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return entries;
    }
}
