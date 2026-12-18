
package relief;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StorageLocation implements InventoryComponent {

    private final String name;
    private final List<InventoryItem> items = new ArrayList<>();

    public StorageLocation(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Storage location name is required."
            );
        }

        this.name = name.trim();
    }

    // Only InventoryItem objects can be added to a storage location.
    public void addItem(InventoryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        if (items.contains(item)) {
            throw new IllegalArgumentException(
                "Item already exists in this location."
            );
        }

        items.add(item);
    }

    public void removeItem(InventoryItem item) {
        if (!items.remove(item)) {
            throw new IllegalArgumentException(
                "Item does not exist in this location."
            );
        }
    }

    public List<InventoryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getTotalQuantity() {
        int total = 0;

        for (InventoryItem item : items) {
            total += item.getTotalQuantity();
        }

        return total;
    }

    @Override
    public List<InventoryComponent> getChildren() {
        return Collections.unmodifiableList(new ArrayList<InventoryComponent>(items));
    }
}
