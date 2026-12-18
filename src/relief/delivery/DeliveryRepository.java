package relief.delivery;

import relief.data.Database;
import relief.dispatch.Volunteer;
import relief.people.PeopleRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DeliveryRepository {

    private final Database db;
    private final PeopleRepository people;

    public DeliveryRepository(Database db, PeopleRepository people) {
        this.db = db;
        this.people = people;
        db.execute("CREATE TABLE IF NOT EXISTS deliveries (id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " request_id INTEGER NOT NULL, partner_id INTEGER, item_id INTEGER NOT NULL, item_name TEXT NOT NULL," +
            " quantity INTEGER NOT NULL, state TEXT NOT NULL, volunteer_id TEXT, pickup_time TEXT NOT NULL DEFAULT ''," +
            " note TEXT NOT NULL DEFAULT '', attempts INTEGER NOT NULL DEFAULT 1)");
    }

    public Delivery create(long requestId, Long partnerId, long itemId, String itemName, int quantity) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO deliveries(request_id, partner_id, item_id, item_name, quantity, state)" +
                " VALUES (?,?,?,?,?,'Pending')", Statement.RETURN_GENERATED_KEYS)) {
            p.setLong(1, requestId);
            if (partnerId == null) p.setNull(2, Types.INTEGER); else p.setLong(2, partnerId);
            p.setLong(3, itemId);
            p.setString(4, itemName);
            p.setInt(5, quantity);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) {
                k.next();
                return new Delivery(k.getLong(1), requestId, partnerId, itemId, itemName, quantity);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    public void save(Delivery d) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "UPDATE deliveries SET state=?, volunteer_id=?, pickup_time=?, note=?, attempts=? WHERE id=?")) {
            p.setString(1, d.getStatus());
            if (d.getVolunteer() == null) p.setNull(2, Types.VARCHAR); else p.setString(2, d.getVolunteer().getId());
            p.setString(3, d.getPickupTime());
            p.setString(4, d.getNote());
            p.setInt(5, d.getAttempts());
            p.setLong(6, d.getId());
            p.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        if (d.getVolunteer() != null) {
            people.setVolunteerAvailable(d.getVolunteer().getId(), d.getVolunteer().isAvailable());
        }
    }

    public Delivery find(long id) {
        for (Delivery d : list()) {
            if (d.getId() == id) return d;
        }
        throw new IllegalArgumentException("Delivery #" + id + " not found.");
    }

    public List<Delivery> list() {
        List<Delivery> list = new ArrayList<>();
        try (Connection c = db.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM deliveries ORDER BY id DESC")) {
            while (r.next()) {
                long pid = r.getLong("partner_id");
                Long partnerId = r.wasNull() ? null : pid;
                Delivery d = new Delivery(r.getLong("id"), r.getLong("request_id"), partnerId,
                    r.getLong("item_id"), r.getString("item_name"), r.getInt("quantity"));
                String volunteerId = r.getString("volunteer_id");
                Volunteer volunteer = volunteerId == null ? null : people.findVolunteer(volunteerId);
                d.restore(r.getString("state"), volunteer, r.getString("pickup_time"),
                    r.getString("note"), r.getInt("attempts"));
                list.add(d);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return list;
    }
}
