package relief.allocation;

import relief.ReliefRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UrgencyFirstPolicy implements AllocationPolicy {
    @Override
    public String getName() {
        return "Urgency-first";
    }

    @Override
    public List<AllocationLine> allocate(List<ReliefRequest> requests, int available) {
        List<ReliefRequest> ordered = new ArrayList<>(requests);
        Collections.sort(ordered, new MostUrgentComparator());
        return FifoPolicy.giveInOrder(ordered, available);
    }
}
