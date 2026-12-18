package relief.donations;

public class ShelterPackageBuilder extends AidPackageBuilder {
    @Override
    public AidPackage build() {
        if (items.isEmpty()) {
            throw new IllegalStateException("A shelter package must contain at least one item.");
        }
        return new AidPackage("SHELTER", items);
    }
}
