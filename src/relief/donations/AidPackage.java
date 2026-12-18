package relief.donations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AidPackage {
    private String packageType;
    private List<AidItem> items;

    public AidPackage(String packageType, List<AidItem> items) {
        if (packageType == null || packageType.trim().isEmpty()) {
            throw new IllegalArgumentException("Package type cannot be empty.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Package must contain at least one item.");
        }

        for (AidItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Package cannot contain null items.");
            }
        }
        for (int i = 0; i < items.size(); i++) {
            for (int j = i + 1; j < items.size(); j++) {
                if (items.get(i).getInventoryItemId() == items.get(j).getInventoryItemId()) {
                    throw new IllegalArgumentException(
                            "Duplicate inventory item ID: "
                                    + items.get(i).getInventoryItemId()
                    );
                }
            }
        }

        this.packageType = packageType.trim();

        this.items = Collections.unmodifiableList(new ArrayList<>(items));
    }

    public String getPackageType() {
        return packageType;
    }

    public List<AidItem> getItems() {
        return items;
    }
}
