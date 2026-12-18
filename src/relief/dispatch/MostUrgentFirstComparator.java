package relief.dispatch;

import java.util.Comparator;

public class MostUrgentFirstComparator implements Comparator<DispatchRequest> {
    @Override
    public int compare(DispatchRequest first, DispatchRequest second) {
        if (first.getUrgency() != second.getUrgency()) {
            return first.getUrgency().compareTo(second.getUrgency());
        }
        return first.getRequestId().compareTo(second.getRequestId());
    }
}
