package relief.dispatch;

import java.util.Comparator;
import java.util.List;

public class HardestFirstComparator implements Comparator<DispatchRequest> {
    private VolunteerFinder finder;
    private List<Volunteer> volunteers;

    public HardestFirstComparator(VolunteerFinder finder, List<Volunteer> volunteers) {
        this.finder = finder;
        this.volunteers = volunteers;
    }

    @Override
    public int compare(DispatchRequest first, DispatchRequest second) {
        int firstCount = finder.countSuitable(volunteers, first);
        int secondCount = finder.countSuitable(volunteers, second);
        if (firstCount != secondCount) {
            return firstCount - secondCount;
        }
        return new MostUrgentFirstComparator().compare(first, second);
    }
}
