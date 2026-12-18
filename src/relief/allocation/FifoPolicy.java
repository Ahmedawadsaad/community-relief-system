package relief.allocation;

import relief.ReliefRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FifoPolicy implements AllocationPolicy {

    @Override
    public String getName() {
        return "FIFO";
    }

    @Override
    public List<AllocationLine> allocate(List<ReliefRequest> requests, int available) {
        List<ReliefRequest> ordered = new ArrayList<>(requests);
        ordered.sort(Comparator.comparingLong(r -> r.id));
        return giveInOrder(ordered, available);
    }

    static List<AllocationLine> giveInOrder(List<ReliefRequest> ordered, int available) {
        List<AllocationLine> lines = new ArrayList<>();
        int left = available;
        for (ReliefRequest request : ordered) {
            int give = Math.min(left, request.outstanding());
            lines.add(new AllocationLine(request, give));
            left -= give;
        }
        return lines;
    }
}
