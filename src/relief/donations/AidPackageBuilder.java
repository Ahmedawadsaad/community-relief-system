package relief.donations;

import java.util.ArrayList;
import java.util.List;

public abstract class AidPackageBuilder {
    protected List<AidItem> items = new ArrayList<>();

    public void reset() {
        items.clear();
    }

    public void addItem(AidItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Aid item cannot be null.");
        }
        for (AidItem existing : items) {
            if (existing.getInventoryItemId() == item.getInventoryItemId()) {
                throw new IllegalArgumentException("Duplicate inventory item ID: " + item.getInventoryItemId());
            }
        }
        items.add(item);
    }

    public abstract AidPackage build();
}
