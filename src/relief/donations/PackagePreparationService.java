package relief.donations;

import relief.InventoryService;

import java.util.ArrayList;
import java.util.List;

public class PackagePreparationService {

    private final AidPackageDirector director;
    private final InventoryService inventoryService;

    public PackagePreparationService(
            AidPackageDirector director,
            InventoryService inventoryService) {

        if (director == null) {
            throw new IllegalArgumentException(
                "Package director cannot be null."
            );
        }

        if (inventoryService == null) {
            throw new IllegalArgumentException(
                "Inventory service cannot be null."
            );
        }

        this.director = director;
        this.inventoryService = inventoryService;
    }

    public AidPackage preparePackage(
            AidPackageBuilder builder,
            List<AidItem> items) {

        // Construct the package using the Builder pattern.
        AidPackage aidPackage =
            director.constructPackage(builder, items);

        // Keep track of successfully reserved items.
        List<AidItem> reservedItems = new ArrayList<>();

        try {
            for (AidItem item : aidPackage.getItems()) {

                // Reserve stock directly.
                // The inventory repository performs an atomic check.
                inventoryService.reserveStock(
                    item.getInventoryItemId(),
                    item.getQuantity()
                );

                reservedItems.add(item);
            }

            return aidPackage;

        } catch (RuntimeException reservationFailure) {

            IllegalStateException preparationFailure =
                new IllegalStateException(
                    "Package preparation failed. "
                    + "Previously reserved stock will be restored "
                    + "where possible.",
                    reservationFailure
                );

            // Roll back successful reservations in reverse order.
            for (int i = reservedItems.size() - 1; i >= 0; i--) {

                AidItem item = reservedItems.get(i);

                try {
                    inventoryService.releaseStock(
                        item.getInventoryItemId(),
                        item.getQuantity()
                    );

                } catch (RuntimeException rollbackFailure) {

                    // Preserve rollback errors instead of hiding them.
                    preparationFailure.addSuppressed(rollbackFailure);
                }
            }

            throw preparationFailure;
        }
    }
}
