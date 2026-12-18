package relief.allocation;

import relief.ReliefRequest;

import java.util.Comparator;

public class OldestFirstComparator implements Comparator<ReliefRequest> {
    @Override
    public int compare(ReliefRequest first, ReliefRequest second) {
        return Long.compare(first.getId(), second.getId());
    }
}
