
package relief.donations;

import java.util.ArrayList;
import java.util.List;

public class AidPackageBuilderTest {

    public static void main(String[] args) {

        AidPackageDirector director = new AidPackageDirector();

        // Test 1: Construct a food package
        List<AidItem> foodItems = new ArrayList<>();
        foodItems.add(new AidItem(1, "Rice", 5));
        foodItems.add(new AidItem(2, "Pasta", 3));

        AidPackage foodPackage = director.constructPackage(
                new FoodPackageBuilder(), foodItems
        );

        if (!"FOOD".equals(foodPackage.getPackageType())
                || foodPackage.getItems().size() != 2) {
            throw new AssertionError("Food package test failed.");
        }

        System.out.println("TEST 1 PASSED: Food package constructed.");

        // Test 2: Construct a medical package
        List<AidItem> medicalItems = new ArrayList<>();
        medicalItems.add(new AidItem(3, "Bandages", 10));
        medicalItems.add(new AidItem(4, "Antiseptic", 2));

        AidPackage medicalPackage = director.constructPackage(
                new MedicalPackageBuilder(), medicalItems
        );

        if (!"MEDICAL".equals(medicalPackage.getPackageType())
                || medicalPackage.getItems().size() != 2) {
            throw new AssertionError("Medical package test failed.");
        }

        System.out.println("TEST 2 PASSED: Medical package constructed.");

        // Test 3: Empty package must be rejected
        try {
            director.constructPackage(
                    new FoodPackageBuilder(), new ArrayList<>()
            );

            throw new AssertionError("Empty package was accepted.");

        } catch (IllegalArgumentException expected) {
            System.out.println("TEST 3 PASSED: Empty package rejected.");
        }

        // Test 4: Builder reset must prevent old items from carrying over
        FoodPackageBuilder builder = new FoodPackageBuilder();

        builder.addItem(new AidItem(1, "Rice", 5));
        builder.reset();
        builder.addItem(new AidItem(2, "Pasta", 3));

        AidPackage resetPackage = builder.build();

        if (resetPackage.getItems().size() != 1
                || !"Pasta".equals(
                resetPackage.getItems().get(0).getItemName())) {
            throw new AssertionError("Builder reset test failed.");
        }

        System.out.println("TEST 4 PASSED: Builder reset works.");

        // Test 5: Original list cannot modify the completed package
        List<AidItem> originalItems = new ArrayList<>();
        originalItems.add(new AidItem(5, "Water", 10));

        AidPackage immutablePackage =
                new AidPackage("EMERGENCY", originalItems);

        originalItems.clear();

        if (immutablePackage.getItems().size() != 1) {
            throw new AssertionError(
                    "Package changed when original list was modified."
            );
        }

        System.out.println(
                "TEST 5 PASSED: Defensive copy protects package contents."
        );

        // Test 6: Null items must be rejected
        List<AidItem> invalidItems = new ArrayList<>();
        invalidItems.add(null);

        try {
            new AidPackage("FOOD", invalidItems);

            throw new AssertionError("Null item was accepted.");

        } catch (IllegalArgumentException expected) {
            System.out.println(
                    "TEST 6 PASSED: Null package items rejected."
            );
        }

        // Test 7: Returned item list must be unmodifiable
        try {
            immutablePackage.getItems().clear();

            throw new AssertionError(
                    "Package contents were externally modified."
            );

        } catch (UnsupportedOperationException expected) {
            System.out.println(
                    "TEST 7 PASSED: Package contents are unmodifiable."
            );
        }
        // Test 8: Food builder rejects duplicate inventory IDs
        testFoodBuilderRejectsDuplicateInventoryIds();

        // Test 9: Medical builder rejects duplicate inventory IDs
        testMedicalBuilderRejectsDuplicateInventoryIds();


        System.out.println("\nALL BUILDER TESTS PASSED.");


    }
    private static void testFoodBuilderRejectsDuplicateInventoryIds() {
        FoodPackageBuilder builder = new FoodPackageBuilder();

        builder.addItem(new AidItem(1, "Rice", 5));

        boolean rejected = false;

        try {
            builder.addItem(new AidItem(1, "Rice", 3));
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        AidPackage result = builder.build();

        if (!rejected || result.getItems().size() != 1
                || result.getItems().get(0).getQuantity() != 5) {
            throw new AssertionError("Food builder duplicate-ID test failed.");
        }

        System.out.println(
                "TEST 8 PASSED: Food builder rejects duplicate IDs without changing existing items."
        );
    }

    private static void testMedicalBuilderRejectsDuplicateInventoryIds() {
        MedicalPackageBuilder builder = new MedicalPackageBuilder();

        builder.addItem(new AidItem(2, "Bandages", 10));

        boolean rejected = false;

        try {
            builder.addItem(new AidItem(2, "Bandages", 4));
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        AidPackage result = builder.build();

        if (!rejected || result.getItems().size() != 1
                || result.getItems().get(0).getQuantity() != 10) {
            throw new AssertionError("Medical builder duplicate-ID test failed.");
        }

        System.out.println(
                "TEST 9 PASSED: Medical builder rejects duplicate IDs without changing existing items."
        );
    }
}
