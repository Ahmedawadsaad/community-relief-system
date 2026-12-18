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
    private Database db;

    public EventStore(Database db) {
        this.db = db;
        db.execute("CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY AUTOINCREMENT, at TEXT NOT NULL," +
            " kind TEXT NOT NULL, message TEXT NOT NULL, partner_id INTEGER)");
    }

    @Override
    public void onEvent(ReliefEvent event) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO events(at, kind, message, partner_id) VALUES (?,?,?,?)")) {
            statement.setString(1, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            statement.setString(2, event.getKind().name());
            statement.setString(3, event.getMessage());
            if (event.getPartnerId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setLong(4, event.getPartnerId());
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not store event: " + e.getMessage(), e);
        }
    }

    public List<String> recent(Long partnerId, int limit) {
        List<String> lines = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY id DESC LIMIT " + limit;
        if (partnerId != null) {
            sql = "SELECT * FROM events WHERE partner_id = " + partnerId + " ORDER BY id DESC LIMIT " + limit;
        }
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                lines.add(result.getString("at") + "  " + result.getString("kind") + ": " + result.getString("message"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return lines;
    }

    public List<String> alerts(int limit) {
        List<String> lines = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                "SELECT * FROM events WHERE kind IN ('STOCK_LOW','SHORTAGE_ESCALATED') ORDER BY id DESC LIMIT " + limit)) {
            while (result.next()) {
                lines.add(result.getString("at") + "  " + result.getString("kind") + ": " + result.getString("message"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return lines;
    }
}
