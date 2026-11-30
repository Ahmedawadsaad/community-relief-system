package relief;

import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static relief.ReliefRequest.*;

final class RequestRepository {
    private final String url;

    RequestRepository(Path db) throws SQLException {
        url = "jdbc:sqlite:" + db.toAbsolutePath();
        try (Connection c = open(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS requests (" +
                "id INTEGER PRIMARY KEY, type TEXT NOT NULL, beneficiary TEXT NOT NULL," +
                "details TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'SUBMITTED')");
        }
    }

    private Connection open() throws SQLException { return DriverManager.getConnection(url); }

    long insert(Type type, String name, String details) throws SQLException {
        try (Connection c = open();
             PreparedStatement p = c.prepareStatement(
                 "INSERT INTO requests(type,beneficiary,details) VALUES(?,?,?) RETURNING id")) {
            p.setString(1, type.name());
            p.setString(2, name);
            p.setString(3, details);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new SQLException("Missing request ID.");
                return r.getLong(1);
            }
        }
    }

    List<ReliefRequest> list() throws SQLException {
        List<ReliefRequest> requests = new ArrayList<>();
        try (Connection c = open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM requests ORDER BY id DESC")) {
            while (r.next()) {
                Type type = Type.valueOf(r.getString("type"));
                requests.add(RequestCreator.forType(type).create(r.getLong("id"),
                    r.getString("beneficiary"), r.getString("details"),
                    Status.valueOf(r.getString("status"))));
            }
        }
        return requests;
    }

    void process(long id) throws SQLException {
        try (Connection c = open(); PreparedStatement p = c.prepareStatement(
                "UPDATE requests SET status='PROCESSED' WHERE id=? AND status='SUBMITTED'")) {
            p.setLong(1, id);
            if (p.executeUpdate() != 1)
                throw new IllegalStateException("Request is missing or already processed.");
        }
    }
}
