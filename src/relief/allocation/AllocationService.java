package relief.allocation;

import relief.InventoryService;
import relief.ReliefRequest;
import relief.ReliefRequestFacade;
import relief.delivery.DeliveryService;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AllocationService {
    private ReliefRequestFacade requests;
    private InventoryService inventory;
    private DeliveryService deliveries;
    private ReliefEventPublisher publisher;

    public AllocationService(ReliefRequestFacade requests, InventoryService inventory,
                             DeliveryService deliveries, ReliefEventPublisher publisher) {
        this.requests = requests;
        this.inventory = inventory;
        this.deliveries = deliveries;
        this.publisher = publisher;
    }

    public List<AllocationPlan> preview(AllocationPolicy policy) throws SQLException {
        Map<String, List<ReliefRequest>> byItem = new LinkedHashMap<>();
        for (ReliefRequest request : requests.listRequests()) {
            if (request.isOpenForAllocation()) {
                if (!byItem.containsKey(request.getItemName())) {
                    byItem.put(request.getItemName(), new ArrayList<>());
                }
                byItem.get(request.getItemName()).add(request);
            }
        }

        List<AllocationPlan> plans = new ArrayList<>();
        for (Map.Entry<String, List<ReliefRequest>> entry : byItem.entrySet()) {
            long itemId = inventory.findItemIdByName(entry.getKey());
            int available = 0;
            if (itemId > 0) {
                available = inventory.getItemQuantity(itemId);
            }
            List<AllocationLine> lines = policy.allocate(entry.getValue(), available);
            plans.add(new AllocationPlan(entry.getKey(), itemId, available, lines));
        }
        return plans;
    }

    public List<String> commit(AllocationPolicy policy) throws SQLException {
        List<String> results = new ArrayList<>();
        for (AllocationPlan plan : preview(policy)) {
            for (AllocationLine line : plan.getLines()) {
                ReliefRequest request = line.getRequest();
                if (line.getGranted() > 0) {
                    inventory.reserveStock(plan.getItemId(), line.getGranted());
                    requests.addAllocated(request.getId(), line.getGranted());
                    deliveries.createDelivery(request, plan.getItemId(), line.getGranted());
                    publish(ReliefEvent.Kind.STOCK_ALLOCATED, request,
                        line.getGranted() + " x " + plan.getItemName() + " reserved for request #" + request.getId()
                            + " (" + policy.getName() + ")", null);
                    results.add("Request #" + request.getId() + ": reserved " + line.getGranted() + " x " + plan.getItemName());
                }
                if (line.getShortfall() > 0) {
                    publish(ReliefEvent.Kind.SHORTAGE_ESCALATED, request,
                        "Request #" + request.getId() + " is short " + line.getShortfall() + " x " + plan.getItemName(),
                        line.getShortfall());
                    results.add("Request #" + request.getId() + ": short " + line.getShortfall() + " x " + plan.getItemName());
                }
            }
        }
        if (results.isEmpty()) {
            results.add("Nothing to allocate: no approved requests are waiting.");
        }
        return results;
    }

    private void publish(ReliefEvent.Kind kind, ReliefRequest request, String message, Integer level) {
        if (publisher != null) {
            publisher.publish(new ReliefEvent(kind, message, request.getPartnerId(), level));
        }
    }
}
