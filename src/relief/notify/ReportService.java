package relief.notify;

import relief.InventoryService;
import relief.InventoryComponent;
import relief.ReliefRequestFacade;
import relief.ReliefRequest;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds simple reports: inventory levels, pending requests and the event log.
 * Everything is plain text so the GUI can show it in one screen.
 */
public class ReportService {

    private final InventoryService inventory;
    private final ReliefRequestFacade requests;
    private final ReliefEventPublisher publisher;
    private final PartnerNotifier partnerNotifier;
    private final ShortageEscalator escalator;

    public ReportService(InventoryService inventory,
                         ReliefRequestFacade requests,
                         ReliefEventPublisher publisher,
                         PartnerNotifier partnerNotifier,
                         ShortageEscalator escalator) {
        if (inventory == null) throw new IllegalArgumentException("Inventory service is required.");
        if (requests == null) throw new IllegalArgumentException("Request facade is required.");
        if (publisher == null) throw new IllegalArgumentException("Event publisher is required.");
        this.inventory = inventory;
        this.requests = requests;
        this.publisher = publisher;
        this.partnerNotifier = partnerNotifier;
        this.escalator = escalator;
    }

    public String inventoryReport() throws SQLException {
        StringBuilder b = new StringBuilder("== Inventory Report ==\n");
        b.append("Total quantity in stock: ").append(inventory.getTotalInventory()).append("\n\n");
        for (InventoryComponent warehouse : inventory.getAllWarehouses()) {
            b.append(warehouse.getName()).append(" (total ")
             .append(warehouse.getTotalQuantity()).append(")\n");
            relief.Warehouse w = (relief.Warehouse) warehouse;
            for (relief.WarehouseSection s : w.getSections()) {
                b.append("  - ").append(s.getName()).append(" (")
                 .append(s.getTotalQuantity()).append(")\n");
                for (relief.StorageLocation loc : s.getLocations()) {
                    b.append("    - ").append(loc.getName()).append(" (")
                     .append(loc.getTotalQuantity()).append(")\n");
                    for (relief.InventoryItem item : loc.getItems()) {
                        b.append("      * ").append(item.getName()).append(" x ")
                         .append(item.getTotalQuantity()).append("\n");
                    }
                }
            }
        }
        return b.toString();
    }

    public String pendingRequestsReport() throws SQLException {
        StringBuilder b = new StringBuilder("== Pending Requests ==\n");
        int pending = 0;
        for (ReliefRequest r : requests.listRequests()) {
            if (r.status == ReliefRequest.Status.SUBMITTED) {
                b.append("#").append(r.id).append(" ").append(r.type())
                 .append(" - ").append(r.beneficiary).append("\n");
                pending++;
            }
        }
        if (pending == 0) b.append("No pending requests.\n");
        b.append("\nPending count: ").append(pending);
        return b.toString();
    }

    public String notificationsReport() {
        StringBuilder b = new StringBuilder("== Partner Notifications ==\n");
        List<ReliefEvent> list = partnerNotifier.getNotifications();
        if (list.isEmpty()) b.append("No notifications yet.\n");
        for (ReliefEvent e : list) {
            b.append("- ").append(e).append("\n");
        }
        b.append("\nTotal: ").append(list.size()).append("\n");
        b.append("\n== Shortage Alerts ==\n");
        List<String> alerts = escalator.getAlerts();
        if (alerts.isEmpty()) b.append("No shortage alerts.\n");
        for (String a : alerts) {
            b.append("! ").append(a).append("\n");
        }
        return b.toString();
    }

    /** Full report shown on the Reports tab. */
    public String fullReport() throws SQLException {
        return inventoryReport() + "\n" + pendingRequestsReport()
             + "\n" + notificationsReport();
    }
}
