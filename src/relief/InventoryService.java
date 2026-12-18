
package relief;

import java.util.List;

public class InventoryService {

    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }

        this.repository = repository;
    }

    public long createWarehouse(String name) {
        return repository.addWarehouse(name);
    }

    public long createSection(long warehouseId, String name) {
        return repository.addSection(warehouseId, name);
    }

    public long createLocation(long sectionId, String name) {
        return repository.addLocation(sectionId, name);
    }

    public long addItem(long locationId, String name, int quantity) {
        return repository.addItem(locationId, name, quantity);
    }

    // Finds an item by name, creating a default storage chain if needed.
    public long findOrCreateItem(String name) {
        return repository.findOrCreateItem(name);
    }

    public void updateStock(long itemId, int newQuantity) {
        repository.updateStock(itemId, newQuantity);
    }

    public boolean hasAvailableStock(long itemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        return repository.getItemQuantity(itemId) >= quantity;
    }

    public void reserveStock(long itemId, int quantity) {
        repository.decreaseStock(itemId, quantity);
    }

    public void releaseStock(long itemId, int quantity) {
        repository.increaseStock(itemId, quantity);
    }

    public int getItemQuantity(long itemId) {
        return repository.getItemQuantity(itemId);
    }

    public int getTotalInventory() {
        return repository.getTotalInventory();
    }

    public List<Warehouse> getAllWarehouses() {
        return repository.getAllWarehouses();
    }
}
