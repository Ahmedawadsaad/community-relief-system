
package relief.donations;

public class AidItem {

    private final long inventoryItemId;
    private final String itemName;
    private final int quantity;

    public AidItem(long inventoryItemId, String itemName, int quantity) {

        if (inventoryItemId <= 0) {
            throw new IllegalArgumentException(
                    "Inventory item ID must be positive."
            );
        }

        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Item name cannot be empty."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        this.inventoryItemId = inventoryItemId;
        this.itemName = itemName.trim();
        this.quantity = quantity;
    }

    public long getInventoryItemId() {
        return inventoryItemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }
}
