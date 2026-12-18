package relief.kits;

import relief.InventoryService;
import relief.ReliefRequest;
import relief.donations.AidItem;
import relief.donations.AidPackage;
import relief.donations.AidPackageBuilder;
import relief.donations.AidPackageDirector;
import relief.donations.FoodPackageBuilder;
import relief.donations.HygienePackageBuilder;
import relief.donations.MedicalPackageBuilder;
import relief.donations.PackagePreparationService;
import relief.donations.ShelterPackageBuilder;

import java.util.ArrayList;
import java.util.List;

public class KitService {
    public static final String KIT_WAREHOUSE = "Main Warehouse";
    public static final String KIT_SECTION = "Aid Kits";
    public static final String KIT_LOCATION = "Assembled Kits";

    private KitRepository repository;
    private InventoryService inventory;
    private PackagePreparationService preparation;

    public KitService(KitRepository repository, InventoryService inventory) {
        this.repository = repository;
        this.inventory = inventory;
        this.preparation = new PackagePreparationService(new AidPackageDirector(), inventory);
    }

    public void defineKit(KitDefinition kit) {
        repository.save(kit);
    }

    public KitDefinition duplicateKit(String sourceName, String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("New kit name is required.");
        }
        if (repository.exists(newName)) {
            throw new IllegalArgumentException("A kit named " + newName + " already exists.");
        }
        KitDefinition copy = repository.find(sourceName).copy(newName);
        repository.save(copy);
        return copy;
    }

    public List<KitDefinition> listKits() {
        return repository.listKits();
    }

    public AidPackage assembleKits(String kitName, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Number of kits must be positive.");
        }
        KitDefinition kit = repository.find(kitName);

        List<AidItem> items = new ArrayList<>();
        for (KitComponent component : kit.getComponents()) {
            long itemId = inventory.findItemIdByName(component.getItemName());
            if (itemId <= 0) {
                throw new IllegalArgumentException("No stock item called " + component.getItemName() + ".");
            }
            items.add(new AidItem(itemId, component.getItemName(), component.getQuantity() * count));
        }

        AidPackage materials = preparation.preparePackage(builderFor(kit.getType()), items);

        long kitItemId = inventory.findOrCreateItemIn(KIT_WAREHOUSE, KIT_SECTION, KIT_LOCATION, kit.getName());
        inventory.releaseStock(kitItemId, count);
        return materials;
    }

    private AidPackageBuilder builderFor(ReliefRequest.Type type) {
        switch (type) {
            case FOOD:
                return new FoodPackageBuilder();
            case HYGIENE:
                return new HygienePackageBuilder();
            case SHELTER:
                return new ShelterPackageBuilder();
            default:
                return new MedicalPackageBuilder();
        }
    }
}
