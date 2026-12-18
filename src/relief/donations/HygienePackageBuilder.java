package relief.donations;

public class HygienePackageBuilder extends AidPackageBuilder {
    @Override
    public AidPackage build() {
        if (items.isEmpty()) {
            throw new IllegalStateException("A hygiene package must contain at least one item.");
        }
        return new AidPackage("HYGIENE", items);
    }
}
