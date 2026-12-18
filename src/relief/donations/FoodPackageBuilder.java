package relief.donations;

public class FoodPackageBuilder extends AidPackageBuilder {
    @Override
    public AidPackage build() {
        if (items.isEmpty()) {
            throw new IllegalStateException("A food package must contain at least one item.");
        }
        return new AidPackage("FOOD", items);
    }
}
