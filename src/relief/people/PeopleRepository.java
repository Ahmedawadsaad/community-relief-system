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
import java.util.Optional;
import java.util.Set;

public class PeopleRepository {

    private final Database db;

    public PeopleRepository(Database db) {
        if (db == null) throw new IllegalArgumentException("Database is required.");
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
        new PartnerOrganization(0, name, contact, format, true);
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO partners(name, contact, format) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, name.trim());
            p.setString(2, contact == null ? "" : contact.trim());
            p.setString(3, format.name());
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        } catch (SQLException e) {
            throw new IllegalArgumentException("Could not add partner (is the name unique?): " + e.getMessage(), e);
        }
    }

    public void setPartnerActive(long id, boolean active) {
        update("UPDATE partners SET active=? WHERE id=?", active ? 1 : 0, id, "Partner not found.");
    }

    public List<PartnerOrganization> listPartners() {
        List<PartnerOrganization> list = new ArrayList<>();
        try (Connection c = db.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM partners ORDER BY name")) {
            while (r.next()) list.add(partner(r));
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
        return list;
    }

    public Optional<PartnerOrganization> findPartner(long id) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement("SELECT * FROM partners WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? Optional.of(partner(r)) : Optional.empty(); }
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
    }

    private PartnerOrganization partner(ResultSet r) throws SQLException {
        return new PartnerOrganization(r.getLong("id"), r.getString("name"), r.getString("contact"),
            PartnerOrganization.RecordFormat.valueOf(r.getString("format")), r.getInt("active") == 1);
    }

    public Volunteer addVolunteer(String name, Set<Skill> skills, Set<DutyRole> duties, String availability) {
        String id = nextVolunteerId();
        Volunteer v = new Volunteer(id, name, skills, duties, availability, true);
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO volunteers(id, name, skills, duties, availability, available) VALUES (?,?,?,?,?,1)")) {
            p.setString(1, id);
            p.setString(2, v.getName());
            p.setString(3, Database.csv(v.getSkills()));
            p.setString(4, Database.csv(v.getDuties()));
            p.setString(5, v.getAvailability());
            p.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
        return v;
    }

    public void updateVolunteerProfile(String id, Set<DutyRole> duties, String availability) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "UPDATE volunteers SET duties=?, availability=? WHERE id=?")) {
            p.setString(1, Database.csv(duties));
            p.setString(2, availability == null ? "" : availability.trim());
            p.setString(3, id);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException("Volunteer not found: " + id);
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
    }

    public void setVolunteerAvailable(String id, boolean available) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "UPDATE volunteers SET available=? WHERE id=?")) {
            p.setInt(1, available ? 1 : 0);
            p.setString(2, id);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException("Volunteer not found: " + id);
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
    }

    public List<Volunteer> listVolunteers() {
        List<Volunteer> list = new ArrayList<>();
        try (Connection c = db.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM volunteers ORDER BY id")) {
            while (r.next()) list.add(volunteer(r));
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
        return list;
    }

    public Volunteer findVolunteer(String id) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement("SELECT * FROM volunteers WHERE id=?")) {
            p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Volunteer not found: " + id);
                return volunteer(r);
            }
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
    }

    private String nextVolunteerId() {
        try (Connection c = db.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM volunteers")) {
            int n = r.getInt(1) + 1;
            String id;
            do { id = String.format("V%03d", n++); } while (exists(c, id));
            return id;
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
    }

    private boolean exists(Connection c, String id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT 1 FROM volunteers WHERE id=?")) {
            p.setString(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    private Volunteer volunteer(ResultSet r) throws SQLException {
        return new Volunteer(r.getString("id"), r.getString("name"),
            parse(Skill.class, r.getString("skills")), parse(DutyRole.class, r.getString("duties")),
            r.getString("availability"), r.getInt("available") == 1);
    }

    private static <E extends Enum<E>> Set<E> parse(Class<E> type, String csv) {
        Set<E> set = EnumSet.noneOf(type);
        if (csv != null) for (String part : csv.split(",")) if (!part.trim().isEmpty()) set.add(Enum.valueOf(type, part.trim()));
        return set;
    }

    public long addAccount(String username, String displayName, Role role, Long partnerId, String volunteerId) {
        new UserAccount(0, username, displayName, role, partnerId, volunteerId);
        if (partnerId != null && !findPartner(partnerId).isPresent())
            throw new IllegalArgumentException("Partner not found.");
        if (volunteerId != null) findVolunteer(volunteerId);
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO accounts(username, display_name, role, partner_id, volunteer_id) VALUES (?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, username.trim());
            p.setString(2, displayName.trim());
            p.setString(3, role.name());
            if (partnerId == null) p.setNull(4, Types.INTEGER); else p.setLong(4, partnerId);
            if (volunteerId == null) p.setNull(5, Types.VARCHAR); else p.setString(5, volunteerId);
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        } catch (SQLException e) {
            throw new IllegalArgumentException("Could not add account (is the username unique?): " + e.getMessage(), e);
        }
    }

    public List<UserAccount> listAccounts() {
        List<UserAccount> list = new ArrayList<>();
        try (Connection c = db.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM accounts ORDER BY role, display_name")) {
            while (r.next()) {
                long pid = r.getLong("partner_id");
                Long partnerId = r.wasNull() ? null : pid;
                list.add(new UserAccount(r.getLong("id"), r.getString("username"), r.getString("display_name"),
                    Role.valueOf(r.getString("role")), partnerId, r.getString("volunteer_id")));
            }
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
        return list;
    }

    private void update(String sql, int value, long id, String missing) {
        try (Connection c = db.open(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, value);
            p.setLong(2, id);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException(missing);
        } catch (SQLException e) { throw new IllegalStateException(e.getMessage(), e); }
    }
}
