package relief.notify;

import relief.data.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class EventStore implements ReliefObserver {

    private final Database db;

    public EventStore(Database db) {
        this.db = db;
        db.execute("CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY AUTOINCREMENT, at TEXT NOT NULL," +
            " kind TEXT NOT NULL, message TEXT NOT NULL, partner_id INTEGER)");
    }

    @Override
    public void onEvent(ReliefEvent event) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO events(at, kind, message, partner_id) VALUES (?,?,?,?)")) {
            p.setString(1, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            p.setString(2, event.getKind().name());
            p.setString(3, event.getMessage());
            if (event.getPartnerId() == null) p.setNull(4, Types.INTEGER); else p.setLong(4, event.getPartnerId());
            p.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not store event: " + e.getMessage(), e);
        }
    }

    public List<String> recent(Long partnerId, int limit) {
        List<String> lines = new ArrayList<>();
        String sql = partnerId == null
            ? "SELECT * FROM events ORDER BY id DESC LIMIT " + limit
            : "SELECT * FROM events WHERE partner_id = " + partnerId + " ORDER BY id DESC LIMIT " + limit;
        try (Connection c = db.open(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                lines.add(r.getString("at") + "  " + r.getString("kind") + ": " + r.getString("message"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return lines;
    }

    public List<String> alerts(int limit) {
        List<String> lines = new ArrayList<>();
        try (Connection c = db.open(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT * FROM events WHERE kind IN ('STOCK_LOW','SHORTAGE_ESCALATED') ORDER BY id DESC LIMIT " + limit)) {
            while (r.next()) {
                lines.add(r.getString("at") + "  " + r.getString("kind") + ": " + r.getString("message"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return lines;
    }
}
