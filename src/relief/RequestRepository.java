package relief;

import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import relief.data.Database;
import relief.dispatch.Urgency;

import static relief.ReliefRequest.*;

final class RequestRepository {
    private final Database db;

    RequestRepository(Path file) {
        db = new Database(file);
        db.execute("CREATE TABLE IF NOT EXISTS requests (" +
            "id INTEGER PRIMARY KEY, type TEXT NOT NULL, beneficiary TEXT NOT NULL," +
            "details TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'SUBMITTED')");
        db.addColumnIfMissing("requests", "partner_id", "INTEGER");
        db.addColumnIfMissing("requests", "urgency", "TEXT NOT NULL DEFAULT 'MEDIUM'");
        db.addColumnIfMissing("requests", "household_size", "INTEGER NOT NULL DEFAULT 1");
        db.addColumnIfMissing("requests", "item_name", "TEXT NOT NULL DEFAULT ''");
        db.addColumnIfMissing("requests", "quantity", "INTEGER NOT NULL DEFAULT 1");
        db.addColumnIfMissing("requests", "allocated", "INTEGER NOT NULL DEFAULT 0");
        db.addColumnIfMissing("requests", "reason", "TEXT NOT NULL DEFAULT ''");
        db.addColumnIfMissing("requests", "created_at", "TEXT NOT NULL DEFAULT ''");
    }

    long insert(Type type, RequestData d) throws SQLException {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO requests(type,beneficiary,details,partner_id,urgency,household_size,item_name,quantity,created_at)" +
                " VALUES(?,?,?,?,?,?,?,?,?) RETURNING id")) {
            p.setString(1, type.name());
            p.setString(2, d.beneficiary);
            p.setString(3, d.details);
            if (d.partnerId == null) p.setNull(4, Types.INTEGER); else p.setLong(4, d.partnerId);
            p.setString(5, d.urgency.name());
            p.setInt(6, d.householdSize);
            p.setString(7, d.itemName);
            p.setInt(8, d.quantity);
            p.setString(9, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new SQLException("Missing request ID.");
                return r.getLong(1);
            }
        }
    }

    List<ReliefRequest> list() throws SQLException {
        List<ReliefRequest> requests = new ArrayList<>();
        try (Connection c = db.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM requests ORDER BY id DESC")) {
            while (r.next()) requests.add(read(r));
        }
        return requests;
    }

    ReliefRequest find(long id) throws SQLException {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement("SELECT * FROM requests WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Request #" + id + " not found.");
                return read(r);
            }
        }
    }

    private ReliefRequest read(ResultSet r) throws SQLException {
        Type type = Type.valueOf(r.getString("type"));
        long pid = r.getLong("partner_id");
        Long partnerId = r.wasNull() ? null : pid;
        RequestData d = new RequestData(partnerId, r.getString("beneficiary"), r.getString("details"),
            Urgency.valueOf(r.getString("urgency")), r.getInt("household_size"),
            r.getString("item_name"), r.getInt("quantity"));
        return RequestCreator.forType(type).create(r.getLong("id"), d,
            Status.valueOf(r.getString("status")), r.getInt("allocated"),
            r.getString("reason"), r.getString("created_at"));
    }

    void process(long id) throws SQLException {
        transition(id, Status.SUBMITTED, Status.PROCESSED, "", "Request is missing or already processed.");
    }

    void transition(long id, Status from, Status to, String reason, String error) throws SQLException {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "UPDATE requests SET status=?, reason=? WHERE id=? AND status=?")) {
            p.setString(1, to.name());
            p.setString(2, reason == null ? "" : reason);
            p.setLong(3, id);
            p.setString(4, from.name());
            if (p.executeUpdate() != 1) throw new IllegalStateException(error);
        }
    }

    void changeAllocated(long id, int amount) throws SQLException {
        ReliefRequest request = find(id);
        if (request.status != Status.APPROVED && request.status != Status.PARTIALLY_ALLOCATED
                && request.status != Status.ALLOCATED) {
            throw new IllegalStateException("Request #" + id + " cannot be allocated now.");
        }

        int newAllocated = request.allocated + amount;
        if (newAllocated < 0) newAllocated = 0;

        Status newStatus;
        if (newAllocated >= request.quantity) newStatus = Status.ALLOCATED;
        else if (newAllocated > 0) newStatus = Status.PARTIALLY_ALLOCATED;
        else newStatus = Status.APPROVED;

        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "UPDATE requests SET allocated=?, status=? WHERE id=?")) {
            p.setInt(1, newAllocated);
            p.setString(2, newStatus.name());
            p.setLong(3, id);
            p.executeUpdate();
        }
    }

    void markDelivered(long id) throws SQLException {
        transition(id, Status.ALLOCATED, Status.DELIVERED, "", "Request #" + id + " is not fully allocated.");
    }
}
