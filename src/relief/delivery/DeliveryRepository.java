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
    private Database db;
    private PeopleRepository people;

    public DeliveryRepository(Database db, PeopleRepository people) {
        this.db = db;
        this.people = people;
        db.execute("CREATE TABLE IF NOT EXISTS deliveries (id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " request_id INTEGER NOT NULL, partner_id INTEGER, item_id INTEGER NOT NULL, item_name TEXT NOT NULL," +
            " quantity INTEGER NOT NULL, state TEXT NOT NULL, volunteer_id TEXT, pickup_time TEXT NOT NULL DEFAULT ''," +
            " note TEXT NOT NULL DEFAULT '', attempts INTEGER NOT NULL DEFAULT 1)");
    }

    public Delivery create(long requestId, Long partnerId, long itemId, String itemName, int quantity) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO deliveries(request_id, partner_id, item_id, item_name, quantity, state)" +
                " VALUES (?,?,?,?,?,'Pending')", Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, requestId);
            if (partnerId == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setLong(2, partnerId);
            }
            statement.setLong(3, itemId);
            statement.setString(4, itemName);
            statement.setInt(5, quantity);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Delivery(keys.getLong(1), requestId, partnerId, itemId, itemName, quantity);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    public void save(Delivery delivery) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "UPDATE deliveries SET state=?, volunteer_id=?, pickup_time=?, note=?, attempts=? WHERE id=?")) {
            statement.setString(1, delivery.getStatus());
            if (delivery.getVolunteer() == null) {
                statement.setNull(2, Types.VARCHAR);
            } else {
                statement.setString(2, delivery.getVolunteer().getId());
            }
            statement.setString(3, delivery.getPickupTime());
            statement.setString(4, delivery.getNote());
            statement.setInt(5, delivery.getAttempts());
            statement.setLong(6, delivery.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        if (delivery.getVolunteer() != null) {
            people.setVolunteerAvailable(delivery.getVolunteer().getId(), delivery.getVolunteer().isAvailable());
        }
    }

    public Delivery find(long id) {
        for (Delivery delivery : list()) {
            if (delivery.getId() == id) {
                return delivery;
            }
        }
        throw new IllegalArgumentException("Delivery #" + id + " not found.");
    }

    public List<Delivery> list() {
        List<Delivery> list = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM deliveries ORDER BY id DESC")) {
            while (result.next()) {
                long pid = result.getLong("partner_id");
                Long partnerId = pid;
                if (result.wasNull()) {
                    partnerId = null;
                }
                Delivery delivery = new Delivery(result.getLong("id"), result.getLong("request_id"), partnerId,
                    result.getLong("item_id"), result.getString("item_name"), result.getInt("quantity"));
                String volunteerId = result.getString("volunteer_id");
                Volunteer volunteer = null;
                if (volunteerId != null) {
                    volunteer = people.findVolunteer(volunteerId);
                }
                delivery.restore(result.getString("state"), volunteer, result.getString("pickup_time"),
                    result.getString("note"), result.getInt("attempts"));
                list.add(delivery);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return list;
    }
}
