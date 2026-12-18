package relief.kits;

import relief.ReliefRequest;
import relief.data.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KitRepository {
    private Database db;

    public KitRepository(Database db) {
        this.db = db;
        db.execute(
            "CREATE TABLE IF NOT EXISTS kit_definitions (name TEXT PRIMARY KEY, type TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS kit_components (kit_name TEXT NOT NULL REFERENCES kit_definitions(name)" +
                " ON DELETE CASCADE, item_name TEXT NOT NULL, quantity INTEGER NOT NULL CHECK (quantity > 0))");
    }

    public void save(KitDefinition kit) {
        try (Connection connection = db.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement del = connection.prepareStatement("DELETE FROM kit_definitions WHERE name=?");
                 PreparedStatement kitRow = connection.prepareStatement("INSERT INTO kit_definitions(name, type) VALUES (?,?)");
                 PreparedStatement part = connection.prepareStatement(
                     "INSERT INTO kit_components(kit_name, item_name, quantity) VALUES (?,?,?)")) {
                del.setString(1, kit.getName());
                del.executeUpdate();
                kitRow.setString(1, kit.getName());
                kitRow.setString(2, kit.getType().name());
                kitRow.executeUpdate();
                for (KitComponent component : kit.getComponents()) {
                    part.setString(1, kit.getName());
                    part.setString(2, component.getItemName());
                    part.setInt(3, component.getQuantity());
                    part.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save kit: " + e.getMessage(), e);
        }
    }

    public boolean exists(String name) {
        for (KitDefinition kit : listKits()) {
            if (kit.getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }

    public List<KitDefinition> listKits() {
        List<KitDefinition> kits = new ArrayList<>();
        try (Connection connection = db.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM kit_definitions ORDER BY name")) {
            List<String[]> rows = new ArrayList<>();
            while (result.next()) {
                rows.add(new String[]{result.getString("name"), result.getString("type")});
            }
            for (String[] row : rows) {
                kits.add(new KitDefinition(row[0], ReliefRequest.Type.valueOf(row[1]), components(connection, row[0])));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
        return kits;
    }

    public KitDefinition find(String name) {
        for (KitDefinition kit : listKits()) {
            if (kit.getName().equals(name)) {
                return kit;
            }
        }
        throw new IllegalArgumentException("Kit not found: " + name);
    }

    private List<KitComponent> components(Connection connection, String kitName) throws SQLException {
        List<KitComponent> list = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT item_name, quantity FROM kit_components WHERE kit_name=? ORDER BY rowid")) {
            statement.setString(1, kitName);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    list.add(new KitComponent(result.getString(1), result.getInt(2)));
                }
            }
        }
        return list;
    }
}
