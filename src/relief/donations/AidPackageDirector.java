package relief.donations;

import java.util.List;

public class AidPackageDirector {
    public AidPackage constructPackage(AidPackageBuilder builder, List<AidItem> items) {
        if (builder == null) {
            throw new IllegalArgumentException("Builder cannot be null.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Package must contain at least one item.");
        }

        for (AidItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Package cannot contain null items.");
            }
        }

        builder.reset();

        for (AidItem item : items) {
            builder.addItem(item);
        }

        return builder.build();
    }
}
