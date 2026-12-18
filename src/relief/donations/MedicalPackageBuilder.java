package relief.donations;

public class MedicalPackageBuilder extends AidPackageBuilder {
    @Override
    public AidPackage build() {
        if (items.isEmpty()) {
            throw new IllegalStateException("A medical package must contain at least one item.");
        }
        return new AidPackage("MEDICAL", items);
    }
}
