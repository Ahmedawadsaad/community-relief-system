package relief.allocation;

import relief.ReliefRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FairSharePolicy implements AllocationPolicy {
    @Override
    public String getName() {
        return "Fair-share";
    }

    @Override
    public List<AllocationLine> allocate(List<ReliefRequest> requests, int available) {
        List<ReliefRequest> ordered = new ArrayList<>(requests);
        Collections.sort(ordered, new OldestFirstComparator());

        int[] given = new int[ordered.size()];
        int left = available;
        boolean gaveSomething = true;

        while (left > 0 && gaveSomething) {
            gaveSomething = false;
            for (int i = 0; i < ordered.size() && left > 0; i++) {
                if (given[i] < ordered.get(i).outstanding()) {
                    given[i]++;
                    left--;
                    gaveSomething = true;
                }
            }
        }

        List<AllocationLine> lines = new ArrayList<>();
        for (int i = 0; i < ordered.size(); i++) {
            lines.add(new AllocationLine(ordered.get(i), given[i]));
        }
        return lines;
    }
}
