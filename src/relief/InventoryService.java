
package relief;

import java.util.List;

import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;

public class InventoryService {

    private final InventoryRepository repository;
    private final ReliefEventPublisher publisher;
    private final int lowStockLevel;

    public InventoryService(InventoryRepository repository) {
        this(repository, null, 5);
    }

    public InventoryService(InventoryRepository repository, ReliefEventPublisher publisher, int lowStockLevel) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }

        this.repository = repository;
        this.publisher = publisher;
        this.lowStockLevel = lowStockLevel;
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

    public long findOrCreateItem(String name) {
        return repository.findOrCreateItem(name);
    }

    public long findOrCreateItemIn(String warehouse, String section, String location, String name) {
        return repository.findOrCreateItemIn(warehouse, section, location, name);
    }

    public long findItemIdByName(String name) {
        return repository.findItemIdByName(name);
    }

    public long findLocationId(String warehouse, String section, String location) {
        return repository.findLocationId(warehouse, section, location);
    }

    public String getItemName(long itemId) {
        return repository.getItemName(itemId);
    }

    public void updateStock(long itemId, int newQuantity) {
        repository.updateStock(itemId, newQuantity);
        checkLowStock(itemId);
    }

    public boolean hasAvailableStock(long itemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        return repository.getItemQuantity(itemId) >= quantity;
    }

    public void reserveStock(long itemId, int quantity) {
        repository.decreaseStock(itemId, quantity);
        checkLowStock(itemId);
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

    public List<StockItem> listStockItems() {
        return repository.listStockItems();
    }

    private void checkLowStock(long itemId) {
        if (publisher == null) return;
        int left = repository.getItemQuantity(itemId);
        if (left <= lowStockLevel) {
            publisher.publish(new ReliefEvent(ReliefEvent.Kind.STOCK_LOW,
                "Item " + repository.getItemName(itemId) + " has " + left + " left", null, left));
        }
    }
}
