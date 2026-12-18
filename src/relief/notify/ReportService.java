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
    private InventoryService inventory;
    private ReliefRequestFacade requests;
    private ReliefEventPublisher publisher;
    private PartnerNotifier partnerNotifier;
    private ShortageEscalator escalator;
    private DeliveryService deliveries;
    private DonationService donations;
    private EventStore eventStore;

    public ReportService(InventoryService inventory,
                         ReliefRequestFacade requests,
                         ReliefEventPublisher publisher,
                         PartnerNotifier partnerNotifier,
                         ShortageEscalator escalator) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory service is required.");
        }
        if (requests == null) {
            throw new IllegalArgumentException("Request facade is required.");
        }
        if (publisher == null) {
            throw new IllegalArgumentException("Event publisher is required.");
        }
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
        StringBuilder text = new StringBuilder("== Inventory Report ==\n");
        text.append("Total quantity in stock: ").append(inventory.getTotalInventory()).append("\n\n");
        for (InventoryComponent warehouse : inventory.getAllWarehouses()) {
            printTree(text, warehouse, 0);
        }
        return text.toString();
    }

    private void printTree(StringBuilder text, InventoryComponent node, int depth) {
        for (int i = 0; i < depth; i++) {
            text.append("  ");
        }
        if (node.getChildren().isEmpty() && depth == 3) {
            text.append("* ").append(node.getName()).append(" x ").append(node.getTotalQuantity()).append("\n");
            return;
        }
        if (depth > 0) {
            text.append("- ");
        }
        text.append(node.getName()).append(" (total ").append(node.getTotalQuantity()).append(")\n");
        for (InventoryComponent child : node.getChildren()) {
            printTree(text, child, depth + 1);
        }
    }

    public String pendingRequestsReport() throws SQLException {
        StringBuilder text = new StringBuilder("== Pending Requests ==\n");
        int pending = 0;
        for (ReliefRequest request : requests.listRequests()) {
            if (request.getStatus() == ReliefRequest.Status.SUBMITTED) {
                text.append("#").append(request.getId()).append(" ").append(request.type())
                 .append(" - ").append(request.getBeneficiary()).append("\n");
                pending++;
            }
        }
        if (pending == 0) {
            text.append("No pending requests.\n");
        }
        text.append("\nPending count: ").append(pending);
        return text.toString();
    }

    public String requestStatusReport() throws SQLException {
        Map<ReliefRequest.Status, Integer> counts = new LinkedHashMap<>();
        for (ReliefRequest.Status status : ReliefRequest.Status.values()) {
            counts.put(status, 0);
        }
        Map<String, Integer> unmet = new LinkedHashMap<>();

        List<ReliefRequest> all = requests.listRequests();
        for (ReliefRequest request : all) {
            counts.put(request.getStatus(), counts.get(request.getStatus()) + 1);
            if (request.isOpenForAllocation()) {
                unmet.put(request.getItemName(), unmet.getOrDefault(request.getItemName(), 0) + request.outstanding());
            }
        }

        StringBuilder text = new StringBuilder("== Request Status ==\n");
        for (Map.Entry<ReliefRequest.Status, Integer> e : counts.entrySet()) {
            if (e.getValue() > 0) {
                text.append(String.format("%-20s %d%n", e.getKey(), e.getValue()));
            }
        }
        text.append("Total requests: ").append(all.size()).append("\n\n== Pending Needs (approved, not yet covered) ==\n");
        if (unmet.isEmpty()) {
            text.append("No unmet needs.\n");
        }
        for (Map.Entry<String, Integer> e : unmet.entrySet()) {
            long id = inventory.findItemIdByName(e.getKey());
            int stock = 0;
            if (id > 0) {
                stock = inventory.getItemQuantity(id);
            }
            String warning = "";
            if (stock < e.getValue()) {
                warning = "   <-- SHORTAGE";
            }
            text.append(String.format("%-20s needed %3d   in stock %3d%s%n", e.getKey(), e.getValue(), stock, warning));
        }
        return text.toString();
    }

    public String deliveryOutcomesReport() {
        StringBuilder text = new StringBuilder("== Delivery Outcomes ==\n");
        if (deliveries == null) {
            return text.append("Not connected.\n").toString();
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        List<Delivery> list = deliveries.listDeliveries();
        for (Delivery delivery : list) {
            counts.put(delivery.getStatus(), counts.getOrDefault(delivery.getStatus(), 0) + 1);
        }
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            text.append(String.format("%-18s %d%n", e.getKey(), e.getValue()));
        }
        text.append("Total deliveries: ").append(list.size()).append("\n\n");
        for (Delivery delivery : list) {
            String volunteerName = "-";
            if (delivery.getVolunteer() != null) {
                volunteerName = delivery.getVolunteer().getName();
            }
            text.append(String.format("#%-3d %-18s %2d x %-18s req #%-3d %s %s%n", delivery.getId(), delivery.getStatus(),
                delivery.getQuantity(), delivery.getItemName(), delivery.getRequestId(),
                volunteerName, delivery.getNote()));
        }
        return text.toString();
    }

    public String expiringDonationsReport() throws SQLException {
        StringBuilder text = new StringBuilder("== Donations Expiring Within 60 Days ==\n");
        if (donations == null) {
            return text.append("Not connected.\n").toString();
        }
        LocalDate limit = LocalDate.now().plusDays(60);
        int count = 0;
        for (Donation donation : donations.getAllDonations()) {
            if (donation.getExpirationDate().isEmpty()) {
                continue;
            }
            LocalDate date = LocalDate.parse(donation.getExpirationDate());
            if (!date.isAfter(limit)) {
                text.append("#").append(donation.getId()).append(" ").append(donation.getItemName()).append(" x ")
                 .append(donation.getQuantity()).append(" expires ").append(date);
                if (date.isBefore(LocalDate.now())) {
                    text.append("  (EXPIRED)");
                }
                text.append("\n");
                count++;
            }
        }
        if (count == 0) {
            text.append("None.\n");
        }
        return text.toString();
    }

    public String notificationsReport() {
        StringBuilder text = new StringBuilder("== Partner Notifications ==\n");
        List<ReliefEvent> list = partnerNotifier.getNotifications();
        if (list.isEmpty()) {
            text.append("No notifications yet.\n");
        }
        for (ReliefEvent event : list) {
            text.append("- ").append(event).append("\n");
        }
        text.append("\nTotal: ").append(list.size()).append("\n");
        text.append("\n== Shortage Alerts ==\n");
        List<String> alerts = escalator.getAlerts();
        if (alerts.isEmpty()) {
            text.append("No shortage alerts.\n");
        }
        for (String alert : alerts) {
            text.append("! ").append(alert).append("\n");
        }
        return text.toString();
    }

    public String eventLogReport(Long partnerId) {
        StringBuilder text = new StringBuilder();
        if (eventStore == null) {
            return notificationsReport();
        }
        if (partnerId == null) {
            text.append("== Notifications (all partners) ==\n");
        } else {
            text.append("== Notifications for your organization ==\n");
        }
        List<String> lines = eventStore.recent(partnerId, 200);
        if (lines.isEmpty()) {
            text.append("No notifications yet.\n");
        }
        for (String line : lines) {
            text.append("- ").append(line).append("\n");
        }
        if (partnerId == null) {
            text.append("\n== Shortage Alerts ==\n");
            List<String> alerts = eventStore.alerts(50);
            if (alerts.isEmpty()) {
                text.append("No shortage alerts.\n");
            }
            for (String alert : alerts) {
                text.append("! ").append(alert).append("\n");
            }
        }
        return text.toString();
    }

    public String fullReport() throws SQLException {
        return inventoryReport() + "\n" + pendingRequestsReport() + "\n" + notificationsReport();
    }

    public String operationsReport() throws SQLException {
        return requestStatusReport() + "\n" + deliveryOutcomesReport() + "\n"
            + expiringDonationsReport() + "\n" + inventoryReport();
    }
}
