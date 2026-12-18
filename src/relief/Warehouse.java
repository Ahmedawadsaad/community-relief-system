
package relief;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Warehouse implements InventoryComponent {

    private final String name;
    private final List<WarehouseSection> sections = new ArrayList<>();

    public Warehouse(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Warehouse name is required."
            );
        }

        this.name = name.trim();
    }

    // Only WarehouseSection objects can be added to a warehouse.
    public void addSection(WarehouseSection section) {
        if (section == null) {
            throw new IllegalArgumentException("Section cannot be null.");
        }

        if (sections.contains(section)) {
            throw new IllegalArgumentException(
                "Section already exists in this warehouse."
            );
        }

        sections.add(section);
    }

    public void removeSection(WarehouseSection section) {
        if (!sections.remove(section)) {
            throw new IllegalArgumentException(
                "Section does not exist in this warehouse."
            );
        }
    }

    public List<WarehouseSection> getSections() {
        return Collections.unmodifiableList(sections);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getTotalQuantity() {
        int total = 0;

        for (WarehouseSection section : sections) {
            total += section.getTotalQuantity();
        }

        return total;
    }

    @Override
    public List<InventoryComponent> getChildren() {
        return Collections.unmodifiableList(new ArrayList<InventoryComponent>(sections));
    }
}
