package relief.kits;

public class KitComponent {
    private String itemName;
    private int quantity;

    public KitComponent(String itemName, int quantity) {
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException("Component item is required.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Component quantity must be positive.");
        }
        this.itemName = itemName.trim();
        this.quantity = quantity;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return quantity + " x " + itemName;
    }
}
