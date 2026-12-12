
package relief.donations;

public interface AidPackageBuilder {

    void reset();

    void addItem(AidItem item);

    AidPackage build();
}
