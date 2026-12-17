package relief.donations;

import relief.InventoryRepository;
import relief.InventoryService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class PackagePreparationServiceTest {

    private static class TestInventory {
        InventoryService service;
        long itemA;
        long itemB;

        TestInventory(int quantityA, int quantityB) throws Exception {
            Path database = Files.createTempFile(
                "inventory_test_", ".db"
            );

            InventoryRepository repository =
                new InventoryRepository(database);

            service = new InventoryService(repository);

            long warehouseId = service.createWarehouse("Test Warehouse");
            long sectionId = service.createSection(
                warehouseId, "Test Section"
            );
            long locationId = service.createLocation(
                sectionId, "Test Location"
            );

            itemA = service.addItem(
                locationId, "Medicine A", quantityA
            );

            itemB = service.addItem(
                locationId, "Medicine B", quantityB
            );

            database.toFile().deleteOnExit();
        }
    }

    public static void main(String[] args) throws Exception {

        testSuccessfulPreparation();
        testRollbackAfterInsufficientStock();

        System.out.println(
            "\nALL PACKAGE PREPARATION TESTS PASSED."
        );
    }

    private static void testSuccessfulPreparation() throws Exception {

        TestInventory inventory = new TestInventory(10, 8);

        PackagePreparationService preparationService =
            new PackagePreparationService(
                new AidPackageDirector(),
                inventory.service
            );

        List<AidItem> items = Arrays.asList(
            new AidItem(inventory.itemA, "Medicine A", 3),
            new AidItem(inventory.itemB, "Medicine B", 2)
        );

        AidPackage result = preparationService.preparePackage(
            new MedicalPackageBuilder(),
            items
        );

        if (result.getItems().size() != 2) {
            throw new AssertionError("Incorrect package contents.");
        }

        if (inventory.service.getItemQuantity(inventory.itemA) != 7) {
            throw new AssertionError("Medicine A stock is incorrect.");
        }

        if (inventory.service.getItemQuantity(inventory.itemB) != 6) {
            throw new AssertionError("Medicine B stock is incorrect.");
        }

        System.out.println(
            "TEST 1 PASSED: Package prepared and stock reserved."
        );
    }

    private static void testRollbackAfterInsufficientStock()
            throws Exception {

        TestInventory inventory = new TestInventory(10, 2);

        PackagePreparationService preparationService =
            new PackagePreparationService(
                new AidPackageDirector(),
                inventory.service
            );

        List<AidItem> items = Arrays.asList(
            new AidItem(inventory.itemA, "Medicine A", 3),
            new AidItem(inventory.itemB, "Medicine B", 5)
        );

        boolean failed = false;

        try {
            preparationService.preparePackage(
                new MedicalPackageBuilder(),
                items
            );

        } catch (IllegalStateException expected) {
            failed = true;
        }

        if (!failed) {
            throw new AssertionError(
                "Preparation should fail because Medicine B has insufficient stock."
            );
        }

        if (inventory.service.getItemQuantity(inventory.itemA) != 10) {
            throw new AssertionError(
                "Medicine A stock was not restored."
            );
        }

        if (inventory.service.getItemQuantity(inventory.itemB) != 2) {
            throw new AssertionError(
                "Medicine B stock changed unexpectedly."
            );
        }

        System.out.println(
            "TEST 2 PASSED: Failed preparation restored previous reservations."
        );
    }
}
