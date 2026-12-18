
package relief;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WarehouseSection implements InventoryComponent {

    private final String name;
    private final List<StorageLocation> locations = new ArrayList<>();

    public WarehouseSection(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Section name is required.");
        }

        this.name = name.trim();
    }

    // Only StorageLocation objects can be added to a section.
    public void addLocation(StorageLocation location) {
        if (location == null) {
            throw new IllegalArgumentException("Location cannot be null.");
        }

        if (locations.contains(location)) {
            throw new IllegalArgumentException(
                "Location already exists in this section."
            );
        }

        locations.add(location);
    }

    public void removeLocation(StorageLocation location) {
        if (!locations.remove(location)) {
            throw new IllegalArgumentException(
                "Location does not exist in this section."
            );
        }
    }

    public List<StorageLocation> getLocations() {
        return Collections.unmodifiableList(locations);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getTotalQuantity() {
        int total = 0;

        for (StorageLocation location : locations) {
            total += location.getTotalQuantity();
        }

        return total;
    }

    @Override
    public List<InventoryComponent> getChildren() {
        return Collections.unmodifiableList(new ArrayList<InventoryComponent>(locations));
    }
}
