package relief;

public class InventoryItem implements InventoryComponent {

    private final String name;
    private int quantity;

    public InventoryItem(String name, int quantity) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name is required.");
        }

        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        this.name = name.trim();
        this.quantity = quantity;
    }

    @Override
    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public int getTotalQuantity() {
        return quantity;
    }

    public void addStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }

        quantity += amount;
    }

    public void removeStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }

        if (amount > quantity) {
            throw new IllegalArgumentException("Insufficient stock.");
        }

        quantity -= amount;
    }
}
