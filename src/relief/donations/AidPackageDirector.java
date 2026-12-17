
package relief.donations;

import java.util.List;

public class AidPackageDirector {

    public AidPackage constructPackage(
            AidPackageBuilder builder,
            List<AidItem> items) {

        if (builder == null) {
            throw new IllegalArgumentException("Builder cannot be null.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Package must contain at least one item."
            );
        }

        // Validate all items before starting construction.
        for (AidItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException(
                        "Package cannot contain null items."
                );
            }
        }

        // Start a new construction process.
        builder.reset();

        // Add items through the Builder interface.
        for (AidItem item : items) {
            builder.addItem(item);
        }

        // Return the completed package.
        return builder.build();
    }
}
