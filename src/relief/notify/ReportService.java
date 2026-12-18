package relief.notify;

import relief.InventoryComponent;
import relief.InventoryService;
import relief.ReliefRequest;
import relief.ReliefRequestFacade;
import relief.delivery.Delivery;
import relief.delivery.DeliveryService;
import relief.donations.Donation;
import relief.donations.DonationService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private final InventoryService inventory;
    private final ReliefRequestFacade requests;
    private final ReliefEventPublisher publisher;
    private final PartnerNotifier partnerNotifier;
    private final ShortageEscalator escalator;
    private DeliveryService deliveries;
    private DonationService donations;
    private EventStore eventStore;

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

    public void connect(DeliveryService deliveries, DonationService donations, EventStore eventStore) {
        this.deliveries = deliveries;
        this.donations = donations;
        this.eventStore = eventStore;
    }

    public String inventoryReport() throws SQLException {
        StringBuilder b = new StringBuilder("== Inventory Report ==\n");
        b.append("Total quantity in stock: ").append(inventory.getTotalInventory()).append("\n\n");
        for (InventoryComponent warehouse : inventory.getAllWarehouses()) {
            printTree(b, warehouse, 0);
        }
        return b.toString();
    }

    private void printTree(StringBuilder b, InventoryComponent node, int depth) {
        for (int i = 0; i < depth; i++) b.append("  ");
        if (node.getChildren().isEmpty() && depth == 3) {
            b.append("* ").append(node.getName()).append(" x ").append(node.getTotalQuantity()).append("\n");
            return;
        }
        b.append(depth == 0 ? "" : "- ").append(node.getName())
         .append(" (total ").append(node.getTotalQuantity()).append(")\n");
        for (InventoryComponent child : node.getChildren()) {
            printTree(b, child, depth + 1);
        }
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

    public String requestStatusReport() throws SQLException {
        Map<ReliefRequest.Status, Integer> counts = new LinkedHashMap<>();
        for (ReliefRequest.Status s : ReliefRequest.Status.values()) counts.put(s, 0);
        Map<String, Integer> unmet = new LinkedHashMap<>();

        List<ReliefRequest> all = requests.listRequests();
        for (ReliefRequest r : all) {
            counts.put(r.status, counts.get(r.status) + 1);
            if (r.isOpenForAllocation()) {
                unmet.put(r.itemName, unmet.getOrDefault(r.itemName, 0) + r.outstanding());
            }
        }

        StringBuilder b = new StringBuilder("== Request Status ==\n");
        for (Map.Entry<ReliefRequest.Status, Integer> e : counts.entrySet()) {
            if (e.getValue() > 0) b.append(String.format("%-20s %d%n", e.getKey(), e.getValue()));
        }
        b.append("Total requests: ").append(all.size()).append("\n\n== Pending Needs (approved, not yet covered) ==\n");
        if (unmet.isEmpty()) b.append("No unmet needs.\n");
        for (Map.Entry<String, Integer> e : unmet.entrySet()) {
            long id = inventory.findItemIdByName(e.getKey());
            int stock = id > 0 ? inventory.getItemQuantity(id) : 0;
            b.append(String.format("%-20s needed %3d   in stock %3d%s%n", e.getKey(), e.getValue(), stock,
                stock < e.getValue() ? "   <-- SHORTAGE" : ""));
        }
        return b.toString();
    }

    public String deliveryOutcomesReport() {
        StringBuilder b = new StringBuilder("== Delivery Outcomes ==\n");
        if (deliveries == null) return b.append("Not connected.\n").toString();
        Map<String, Integer> counts = new LinkedHashMap<>();
        List<Delivery> list = deliveries.listDeliveries();
        for (Delivery d : list) counts.put(d.getStatus(), counts.getOrDefault(d.getStatus(), 0) + 1);
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            b.append(String.format("%-18s %d%n", e.getKey(), e.getValue()));
        }
        b.append("Total deliveries: ").append(list.size()).append("\n\n");
        for (Delivery d : list) {
            b.append(String.format("#%-3d %-18s %2d x %-18s req #%-3d %s %s%n", d.getId(), d.getStatus(),
                d.getQuantity(), d.getItemName(), d.getRequestId(),
                d.getVolunteer() == null ? "-" : d.getVolunteer().getName(), d.getNote()));
        }
        return b.toString();
    }

    public String expiringDonationsReport() throws SQLException {
        StringBuilder b = new StringBuilder("== Donations Expiring Within 60 Days ==\n");
        if (donations == null) return b.append("Not connected.\n").toString();
        LocalDate limit = LocalDate.now().plusDays(60);
        int count = 0;
        for (Donation d : donations.getAllDonations()) {
            if (d.getExpirationDate().isEmpty()) continue;
            LocalDate date = LocalDate.parse(d.getExpirationDate());
            if (!date.isAfter(limit)) {
                b.append("#").append(d.getId()).append(" ").append(d.getItemName()).append(" x ")
                 .append(d.getQuantity()).append(" expires ").append(date)
                 .append(date.isBefore(LocalDate.now()) ? "  (EXPIRED)" : "").append("\n");
                count++;
            }
        }
        if (count == 0) b.append("None.\n");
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

    public String eventLogReport(Long partnerId) {
        StringBuilder b = new StringBuilder(partnerId == null
            ? "== Notifications (all partners) ==\n" : "== Notifications for your organization ==\n");
        if (eventStore == null) return notificationsReport();
        List<String> lines = eventStore.recent(partnerId, 200);
        if (lines.isEmpty()) b.append("No notifications yet.\n");
        for (String line : lines) b.append("- ").append(line).append("\n");
        if (partnerId == null) {
            b.append("\n== Shortage Alerts ==\n");
            List<String> alerts = eventStore.alerts(50);
            if (alerts.isEmpty()) b.append("No shortage alerts.\n");
            for (String a : alerts) b.append("! ").append(a).append("\n");
        }
        return b.toString();
    }

    public String fullReport() throws SQLException {
        return inventoryReport() + "\n" + pendingRequestsReport()
             + "\n" + notificationsReport();
    }

    public String operationsReport() throws SQLException {
        return requestStatusReport() + "\n" + deliveryOutcomesReport() + "\n"
            + expiringDonationsReport() + "\n" + inventoryReport();
    }
}
