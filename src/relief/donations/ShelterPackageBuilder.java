
package relief.donations;

import java.util.ArrayList;
import java.util.List;

public class ShelterPackageBuilder implements AidPackageBuilder {

    private final List<AidItem> items = new ArrayList<>();

    @Override
    public void reset() {
        items.clear();
    }



    @Override
    public void addItem(AidItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Aid item cannot be null.");
        }

        for (AidItem existing : items) {
            if (existing.getInventoryItemId() == item.getInventoryItemId()) {
                throw new IllegalArgumentException(
                        "Duplicate inventory item ID: " + item.getInventoryItemId()
                );
            }
        }

        items.add(item);
    }


    @Override
    public AidPackage build() {
        if (items.isEmpty()) {
            throw new IllegalStateException(
                    "A shelter package must contain at least one item."
            );
        }

        return new AidPackage("SHELTER", items);
    }
}
