# Inventory & Warehouse Management
## Member 3 — Composite Design Pattern

### 1. Overview
This module manages the relief inventory and warehouse structure using the Composite Design Pattern.

It allows the system to organize inventory into:
- Warehouses
- Warehouse Sections
- Storage Locations
- Inventory Items

### 2. Design Pattern
**Composite Pattern**

The common interface is `InventoryComponent`, which defines:
- `getName()`
- `getTotalQuantity()`

The structure consists of:

- `InventoryComponent`: Common interface.
- `InventoryItem`: Leaf component.
- `StorageLocation`: Composite containing InventoryItems.
- `WarehouseSection`: Composite containing StorageLocations.
- `Warehouse`: Root Composite containing WarehouseSections.

### 3. Database
The module uses SQLite with the following tables:

- `inventory_warehouses`
- `inventory_sections`
- `inventory_locations`
- `inventory_items`

All inventory tables use separate names to avoid conflicts with other project modules.

### 4. Main Classes

| Class | Responsibility |
|---|---|
| `InventoryComponent` | Common Composite interface |
| `InventoryItem` | Represents an inventory item and its quantity |
| `StorageLocation` | Manages items inside a storage location |
| `WarehouseSection` | Manages storage locations |
| `Warehouse` | Manages warehouse sections |
| `InventoryRepository` | Handles SQLite database operations |
| `InventoryService` | Provides inventory operations for other modules |

### 5. InventoryService Integration API

Other modules can use `InventoryService` without accessing SQL directly.

| Method | Description |
|---|---|
| `hasAvailableStock(itemId, quantity)` | Checks available stock |
| `reserveStock(itemId, quantity)` | Decreases available stock |
| `releaseStock(itemId, quantity)` | Returns stock to inventory |
| `getItemQuantity(itemId)` | Gets the current quantity |
| `getTotalInventory()` | Gets total inventory quantity |
| `getAllWarehouses()` | Loads the Composite warehouse hierarchy |

### 6. Integration Example

```java
InventoryRepository repository =
    new InventoryRepository(Path.of("relief.db"));

InventoryService inventory =
    new InventoryService(repository);

long itemId = 1;
int requiredQuantity = 10;

if (inventory.hasAvailableStock(itemId, requiredQuantity)) {
    inventory.reserveStock(itemId, requiredQuantity);
}
```

The example assumes that the inventory item already exists in the database.

### 7. Integration Notes
- Other modules should use `InventoryService`.
- Inventory items are identified by their database `itemId`.
- `reserveStock` decreases the available quantity.
- `releaseStock` increases the available quantity.
- The inventory module does not implement Aid Package Builder logic.
- SQL execution and package preparation remain outside Member 3's responsibility.

### 8. Technologies
- Java 21
- SQLite
- JDBC
- Object-Oriented Programming
- Composite Design Pattern