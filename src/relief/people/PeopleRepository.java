package relief.people;

import relief.data.Database;
import relief.dispatch.Skill;
import relief.dispatch.Volunteer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class PeopleRepository {
    private Database db;

    public PeopleRepository(Database db) {
        if (db == null) {
            throw new IllegalArgumentException("Database is required.");
        }
        this.db = db;
        db.execute(
            "CREATE TABLE IF NOT EXISTS partners (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE," +
                " contact TEXT NOT NULL DEFAULT '', format TEXT NOT NULL, active INTEGER NOT NULL DEFAULT 1)",
            "CREATE TABLE IF NOT EXISTS volunteers (id TEXT PRIMARY KEY, name TEXT NOT NULL, skills TEXT NOT NULL," +
                " duties TEXT NOT NULL, availability TEXT NOT NULL DEFAULT '', available INTEGER NOT NULL DEFAULT 1)",
            "CREATE TABLE IF NOT EXISTS accounts (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE," +
                " display_name TEXT NOT NULL, role TEXT NOT NULL, partner_id INTEGER REFERENCES partners(id)," +
                " volunteer_id TEXT REFERENCES volunteers(id))");
    }

    public long addPartner(String name, String contact, PartnerOrganization.RecordFormat format) {
        PartnerOrganization partner = new PartnerOrganization(0, name, contact, format, true);
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO partners(name, contact, format) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, partner.getName());
            statement.setString(2, partner.getContact());
            statement.setString(3, format.name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        } catch (SQLException e) {
            throw new IllegalArgumentException("Could not add partner (is the name unique?): " + e.getMessage(), e);
        }
    }

    public void setPartnerActive(long id, boolean active) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "UPDATE partners SET active=? WHERE id=?")) {
            statement.setBoolean(1, active);
            statement.setLong(2, id);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("Partner not found.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    public List<PartnerOrganization> listPartners() {
        List<PartnerOrganization> list = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM partners ORDER BY name")) {
            while (result.next()) {
                list.add(readPartner(result));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return list;
    }

    public PartnerOrganization findPartner(long id) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM partners WHERE id=?")) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return readPartner(result);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private PartnerOrganization readPartner(ResultSet result) throws SQLException {
        return new PartnerOrganization(result.getLong("id"), result.getString("name"), result.getString("contact"),
            PartnerOrganization.RecordFormat.valueOf(result.getString("format")), result.getInt("active") == 1);
    }

    public Volunteer addVolunteer(String name, Set<Skill> skills, Set<DutyRole> duties, String availability) {
        String id = nextVolunteerId();
        Volunteer volunteer = new Volunteer(id, name, skills, duties, availability, true);
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO volunteers(id, name, skills, duties, availability, available) VALUES (?,?,?,?,?,1)")) {
            statement.setString(1, id);
            statement.setString(2, volunteer.getName());
            statement.setString(3, Database.csv(volunteer.getSkills()));
            statement.setString(4, Database.csv(volunteer.getDuties()));
            statement.setString(5, volunteer.getAvailability());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return volunteer;
    }

    public void updateVolunteerProfile(String id, Set<DutyRole> duties, String availability) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "UPDATE volunteers SET duties=?, availability=? WHERE id=?")) {
            statement.setString(1, Database.csv(duties));
            statement.setString(2, availability.trim());
            statement.setString(3, id);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("Volunteer not found: " + id);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    public void setVolunteerAvailable(String id, boolean available) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "UPDATE volunteers SET available=? WHERE id=?")) {
            statement.setBoolean(1, available);
            statement.setString(2, id);
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("Volunteer not found: " + id);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    public List<Volunteer> listVolunteers() {
        List<Volunteer> list = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM volunteers ORDER BY id")) {
            while (result.next()) {
                list.add(readVolunteer(result));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return list;
    }

    public Volunteer findVolunteer(String id) {
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM volunteers WHERE id=?")) {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Volunteer not found: " + id);
                }
                return readVolunteer(result);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private String nextVolunteerId() {
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM volunteers")) {
            int n = result.getInt(1) + 1;
            String id;
            do {
                id = String.format("V%03d", n++);
            } while (exists(connection, id));
            return id;
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private boolean exists(Connection connection, String id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM volunteers WHERE id=?")) {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Volunteer readVolunteer(ResultSet result) throws SQLException {
        return new Volunteer(result.getString("id"), result.getString("name"),
            readSkills(result.getString("skills")), readDuties(result.getString("duties")),
            result.getString("availability"), result.getInt("available") == 1);
    }

    private Set<Skill> readSkills(String text) {
        Set<Skill> skills = EnumSet.noneOf(Skill.class);
        for (String part : text.split(",")) {
            if (!part.isEmpty()) {
                skills.add(Skill.valueOf(part));
            }
        }
        return skills;
    }

    private Set<DutyRole> readDuties(String text) {
        Set<DutyRole> duties = EnumSet.noneOf(DutyRole.class);
        for (String part : text.split(",")) {
            if (!part.isEmpty()) {
                duties.add(DutyRole.valueOf(part));
            }
        }
        return duties;
    }

    public long addAccount(String username, String displayName, Role role, Long partnerId, String volunteerId) {
        new UserAccount(0, username, displayName, role, partnerId, volunteerId);
        if (partnerId != null && findPartner(partnerId) == null) {
            throw new IllegalArgumentException("Partner not found.");
        }
        if (volunteerId != null) {
            findVolunteer(volunteerId);
        }
        try (Connection connection = db.open();
             PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO accounts(username, display_name, role, partner_id, volunteer_id) VALUES (?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username.trim());
            statement.setString(2, displayName.trim());
            statement.setString(3, role.name());
            if (partnerId == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setLong(4, partnerId);
            }
            if (volunteerId == null) {
                statement.setNull(5, Types.VARCHAR);
            } else {
                statement.setString(5, volunteerId);
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        } catch (SQLException e) {
            throw new IllegalArgumentException("Could not add account (is the username unique?): " + e.getMessage(), e);
        }
    }

    public List<UserAccount> listAccounts() {
        List<UserAccount> list = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM accounts ORDER BY role, display_name")) {
            while (result.next()) {
                long pid = result.getLong("partner_id");
                Long partnerId = pid;
                if (result.wasNull()) {
                    partnerId = null;
                }
                list.add(new UserAccount(result.getLong("id"), result.getString("username"), result.getString("display_name"),
                    Role.valueOf(result.getString("role")), partnerId, result.getString("volunteer_id")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return list;
    }
}
