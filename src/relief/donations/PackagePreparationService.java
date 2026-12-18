package relief.donations;

import relief.InventoryService;

import java.util.ArrayList;
import java.util.List;

public class PackagePreparationService {
    private AidPackageDirector director;
    private InventoryService inventoryService;

    public PackagePreparationService(AidPackageDirector director, InventoryService inventoryService) {
        if (director == null) {
            throw new IllegalArgumentException("Package director cannot be null.");
        }

        if (inventoryService == null) {
            throw new IllegalArgumentException("Inventory service cannot be null.");
        }

        this.director = director;
        this.inventoryService = inventoryService;
    }

    public AidPackage preparePackage(AidPackageBuilder builder, List<AidItem> items) {
        AidPackage aidPackage = director.constructPackage(builder, items);

        List<AidItem> reservedItems = new ArrayList<>();

        try {
            for (AidItem item : aidPackage.getItems()) {
                inventoryService.reserveStock(item.getInventoryItemId(), item.getQuantity());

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

            for (int i = reservedItems.size() - 1; i >= 0; i--) {
                AidItem item = reservedItems.get(i);

                try {
                    inventoryService.releaseStock(item.getInventoryItemId(), item.getQuantity());
                } catch (RuntimeException rollbackFailure) {
                    preparationFailure.addSuppressed(rollbackFailure);
                }
            }

            throw preparationFailure;
        }
    }
}
