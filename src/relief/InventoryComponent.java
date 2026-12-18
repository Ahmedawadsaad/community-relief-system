
package relief;

import java.util.Collections;
import java.util.List;

public interface InventoryComponent {

    String getName();

    int getTotalQuantity();

    default List<InventoryComponent> getChildren() {
        return Collections.emptyList();
    }
}
