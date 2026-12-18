package relief.allocation;

import relief.ReliefRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class UrgencyFirstPolicy implements AllocationPolicy {

    @Override
    public String getName() {
        return "Urgency-first";
    }

    @Override
    public List<AllocationLine> allocate(List<ReliefRequest> requests, int available) {
        List<ReliefRequest> ordered = new ArrayList<>(requests);
        ordered.sort(Comparator.comparingInt((ReliefRequest r) -> r.urgency.ordinal())
            .thenComparingLong(r -> r.id));
        return FifoPolicy.giveInOrder(ordered, available);
    }
}
