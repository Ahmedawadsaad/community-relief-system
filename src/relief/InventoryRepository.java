
package relief;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InventoryRepository {

    private final String databaseUrl;

    public InventoryRepository(Path database) {
        if (database == null) {
            throw new IllegalArgumentException("Database path cannot be null.");
        }

        this.databaseUrl = "jdbc:sqlite:" + database.toAbsolutePath();
        createTables();
    }

    private Connection open() throws SQLException {
        Connection connection = DriverManager.getConnection(databaseUrl);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    private void createTables() {
        String[] tables = {
            "CREATE TABLE IF NOT EXISTS inventory_warehouses ( id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE )",

            "CREATE TABLE IF NOT EXISTS inventory_sections ( id INTEGER PRIMARY KEY AUTOINCREMENT, warehouse_id INTEGER NOT NULL, name TEXT NOT NULL, FOREIGN KEY (warehouse_id) REFERENCES inventory_warehouses(id) ON DELETE CASCADE, UNIQUE (warehouse_id, name) )",

            "CREATE TABLE IF NOT EXISTS inventory_locations ( id INTEGER PRIMARY KEY AUTOINCREMENT, section_id INTEGER NOT NULL, name TEXT NOT NULL, FOREIGN KEY (section_id) REFERENCES inventory_sections(id) ON DELETE CASCADE, UNIQUE (section_id, name) )",

            "CREATE TABLE IF NOT EXISTS inventory_items ( id INTEGER PRIMARY KEY AUTOINCREMENT, location_id INTEGER NOT NULL, name TEXT NOT NULL, quantity INTEGER NOT NULL CHECK (quantity >= 0), FOREIGN KEY (location_id) REFERENCES inventory_locations(id) ON DELETE CASCADE, UNIQUE (location_id, name) )"
        };

        try (Connection connection = open();
             Statement statement = connection.createStatement()) {

            for (String sql : tables) {
                statement.execute(sql);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create inventory tables.", e);
        }
    }

    public long addWarehouse(String name) {
        validateName(name);

        return insert(
            "INSERT INTO inventory_warehouses(name) VALUES (?)",
            name
        );
    }

    public long addSection(long warehouseId, String name) {
        validateName(name);

        return insertWithParent(
            "INSERT INTO inventory_sections(warehouse_id, name) VALUES (?, ?)",
            warehouseId,
            name
        );
    }

    public long addLocation(long sectionId, String name) {
        validateName(name);

        return insertWithParent(
            "INSERT INTO inventory_locations(section_id, name) VALUES (?, ?)",
            sectionId,
            name
        );
    }

    public long addItem(long locationId, String name, int quantity) {
        validateName(name);

        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        String sql = "INSERT INTO inventory_items(location_id, name, quantity) VALUES (?, ?, ?)";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, locationId);
            statement.setString(2, name.trim());
            statement.setInt(3, quantity);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }

            throw new SQLException("Failed to retrieve generated item ID.");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to add inventory item.", e);
        }
    }

    public void updateStock(long itemId, int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        String sql = "UPDATE inventory_items SET quantity = ? WHERE id = ?";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, newQuantity);
            statement.setLong(2, itemId);

            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Inventory item not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update stock.", e);
        }
    }

    public int getItemQuantity(long itemId) {
        String sql = "SELECT quantity FROM inventory_items WHERE id = ?";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, itemId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("quantity");
                }

                throw new IllegalArgumentException("Inventory item not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get item quantity.", e);
        }
    }

    public void decreaseStock(long itemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        String sql = "UPDATE inventory_items SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setLong(2, itemId);
            statement.setInt(3, quantity);

            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(
                    "Item not found or insufficient stock."
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to decrease stock.", e);
        }
    }

    public void increaseStock(long itemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        String sql = "UPDATE inventory_items SET quantity = quantity + ? WHERE id = ?";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setLong(2, itemId);

            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Inventory item not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to increase stock.", e);
        }
    }

    public int getTotalInventory() {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM inventory_items";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            return result.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to calculate total inventory.", e);
        }
    }

    public List<Warehouse> getAllWarehouses() {
        List<Warehouse> warehouses = new ArrayList<>();

        String sql = "SELECT id, name FROM inventory_warehouses ORDER BY id";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                long warehouseId = result.getLong("id");
                String warehouseName = result.getString("name");

                Warehouse warehouse = new Warehouse(warehouseName);

                loadSections(connection, warehouseId, warehouse);

                warehouses.add(warehouse);
            }

            return warehouses;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load warehouses.", e);
        }
    }

    private void loadSections(
            Connection connection,
            long warehouseId,
            Warehouse warehouse) throws SQLException {

        String sql = "SELECT id, name FROM inventory_sections WHERE warehouse_id = ? ORDER BY id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, warehouseId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    long sectionId = result.getLong("id");
                    String sectionName = result.getString("name");

                    WarehouseSection section =
                        new WarehouseSection(sectionName);

                    loadLocations(connection, sectionId, section);

                    warehouse.addSection(section);
                }
            }
        }
    }

    private void loadLocations(
            Connection connection,
            long sectionId,
            WarehouseSection section) throws SQLException {

        String sql = "SELECT id, name FROM inventory_locations WHERE section_id = ? ORDER BY id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, sectionId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    long locationId = result.getLong("id");
                    String locationName = result.getString("name");

                    StorageLocation location =
                        new StorageLocation(locationName);

                    loadItems(connection, locationId, location);

                    section.addLocation(location);
                }
            }
        }
    }

    private void loadItems(
            Connection connection,
            long locationId,
            StorageLocation location) throws SQLException {

        String sql = "SELECT name, quantity FROM inventory_items WHERE location_id = ? ORDER BY id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, locationId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    InventoryItem item = new InventoryItem(
                        result.getString("name"),
                        result.getInt("quantity")
                    );

                    location.addItem(item);
                }
            }
        }
    }

    private long insert(String sql, String value) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, value.trim());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }

            throw new SQLException("Failed to retrieve generated ID.");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert inventory record.", e);
        }
    }

    public long findOrCreateItem(String name) {
        // Look for an existing item with this name anywhere in inventory.
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id FROM inventory_items WHERE name = ? LIMIT 1")) {
            statement.setString(1, name.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) return result.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to look up inventory item.", e);
        }

        // Not found: create a default warehouse -> section -> location -> item chain.
        long warehouseId = getWarehouseIdByName("Main Warehouse");
        if (warehouseId <= 0) warehouseId = addWarehouse("Main Warehouse");
        long sectionId = getSectionIdByName(warehouseId, "Unsorted Donations");
        if (sectionId <= 0) sectionId = addSection(warehouseId, "Unsorted Donations");
        long locationId = getLocationIdByName(sectionId, "New Arrivals");
        if (locationId <= 0) locationId = addLocation(sectionId, "New Arrivals");
        long itemId = getItemIdByName(locationId, name.trim());
        if (itemId > 0) return itemId;
        return addItem(locationId, name, 0);
    }

    private long getWarehouseIdByName(String name) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id FROM inventory_warehouses WHERE name = ?")) {
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find warehouse.", e);
        }
    }

    private long getSectionIdByName(long warehouseId, String name) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id FROM inventory_sections WHERE warehouse_id = ? AND name = ?")) {
            statement.setLong(1, warehouseId);
            statement.setString(2, name);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find section.", e);
        }
    }

    private long getLocationIdByName(long sectionId, String name) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id FROM inventory_locations WHERE section_id = ? AND name = ?")) {
            statement.setLong(1, sectionId);
            statement.setString(2, name);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find location.", e);
        }
    }

    private long getItemIdByName(long locationId, String name) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id FROM inventory_items WHERE location_id = ? AND name = ?")) {
            statement.setLong(1, locationId);
            statement.setString(2, name);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find item.", e);
        }
    }

    private long insertWithParent(String sql, long parentId, String name) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, parentId);
            statement.setString(2, name.trim());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }

            throw new SQLException("Failed to retrieve generated ID.");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert inventory record.", e);
        }
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }
    }
}
