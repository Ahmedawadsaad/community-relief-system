package relief.allocation;

import relief.ReliefRequest;

import java.util.Comparator;

public class MostUrgentComparator implements Comparator<ReliefRequest> {
    @Override
    public int compare(ReliefRequest first, ReliefRequest second) {
        if (first.getUrgency() != second.getUrgency()) {
            return first.getUrgency().compareTo(second.getUrgency());
        }
        return Long.compare(first.getId(), second.getId());
    }
}
