package relief;

import relief.data.Database;
import relief.dispatch.Urgency;

import java.nio.file.Path;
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

public class RequestRepository {
    private Database db;

    public RequestRepository(Path file) {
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

    public long insert(ReliefRequest.Type type, RequestData data) throws SQLException {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO requests(type,beneficiary,details,partner_id,urgency,household_size,item_name,quantity,created_at)" +
                " VALUES(?,?,?,?,?,?,?,?,?) RETURNING id")) {
            statement.setString(1, type.name());
            statement.setString(2, data.getBeneficiary());
            statement.setString(3, data.getDetails());
            if (data.getPartnerId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setLong(4, data.getPartnerId());
            }
            statement.setString(5, data.getUrgency().name());
            statement.setInt(6, data.getHouseholdSize());
            statement.setString(7, data.getItemName());
            statement.setInt(8, data.getQuantity());
            statement.setString(9, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Missing request ID.");
                }
                return result.getLong(1);
            }
        }
    }

    public List<ReliefRequest> list() throws SQLException {
        List<ReliefRequest> requests = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM requests ORDER BY id DESC")) {
            while (result.next()) {
                requests.add(read(result));
            }
        }
        return requests;
    }

    public ReliefRequest find(long id) throws SQLException {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM requests WHERE id=?")) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Request #" + id + " not found.");
                }
                return read(result);
            }
        }
    }

    private ReliefRequest read(ResultSet result) throws SQLException {
        ReliefRequest.Type type = ReliefRequest.Type.valueOf(result.getString("type"));
        long pid = result.getLong("partner_id");
        Long partnerId = pid;
        if (result.wasNull()) {
            partnerId = null;
        }
        RequestData data = new RequestData(partnerId, result.getString("beneficiary"), result.getString("details"),
            Urgency.valueOf(result.getString("urgency")), result.getInt("household_size"),
            result.getString("item_name"), result.getInt("quantity"));
        return RequestCreator.forType(type).create(result.getLong("id"), data,
            ReliefRequest.Status.valueOf(result.getString("status")), result.getInt("allocated"),
            result.getString("reason"), result.getString("created_at"));
    }

    public void process(long id) throws SQLException {
        transition(id, ReliefRequest.Status.SUBMITTED, ReliefRequest.Status.PROCESSED, "", "Request is missing or already processed.");
    }

    public void transition(long id, ReliefRequest.Status from, ReliefRequest.Status to, String reason, String error) throws SQLException {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "UPDATE requests SET status=?, reason=? WHERE id=? AND status=?")) {
            statement.setString(1, to.name());
            statement.setString(2, reason);
            statement.setLong(3, id);
            statement.setString(4, from.name());
            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException(error);
            }
        }
    }

    public void changeAllocated(long id, int amount) throws SQLException {
        ReliefRequest request = find(id);
        if (request.getStatus() != ReliefRequest.Status.APPROVED && request.getStatus() != ReliefRequest.Status.PARTIALLY_ALLOCATED
                && request.getStatus() != ReliefRequest.Status.ALLOCATED) {
            throw new IllegalStateException("Request #" + id + " cannot be allocated now.");
        }

        int newAllocated = request.getAllocated() + amount;
        if (newAllocated < 0) {
            newAllocated = 0;
        }

        ReliefRequest.Status newStatus;
        if (newAllocated >= request.getQuantity()) {
            newStatus = ReliefRequest.Status.ALLOCATED;
        } else if (newAllocated > 0) {
            newStatus = ReliefRequest.Status.PARTIALLY_ALLOCATED;
        } else {
            newStatus = ReliefRequest.Status.APPROVED;
        }

        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "UPDATE requests SET allocated=?, status=? WHERE id=?")) {
            statement.setInt(1, newAllocated);
            statement.setString(2, newStatus.name());
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    public void markDelivered(long id) throws SQLException {
        transition(id, ReliefRequest.Status.ALLOCATED, ReliefRequest.Status.DELIVERED, "", "Request #" + id + " is not fully allocated.");
    }
}
