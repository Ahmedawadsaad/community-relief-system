package relief;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Warehouse implements InventoryComponent {
    private String name;
    private List<WarehouseSection> sections = new ArrayList<>();

    public Warehouse(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Warehouse name is required.");
        }

        this.name = name.trim();
    }

    public void addSection(WarehouseSection section) {
        if (section == null) {
            throw new IllegalArgumentException("Section cannot be null.");
        }

        if (sections.contains(section)) {
            throw new IllegalArgumentException("Section already exists in this warehouse.");
        }

        sections.add(section);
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
