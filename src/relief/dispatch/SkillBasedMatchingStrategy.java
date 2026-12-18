package relief.dispatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SkillBasedMatchingStrategy implements MatchingStrategy {
    private VolunteerFinder finder = new VolunteerFinder();

    @Override
    public Map<DispatchRequest, Volunteer> match(List<Volunteer> volunteers, List<DispatchRequest> requests) {
        if (volunteers == null || requests == null) {
            throw new IllegalArgumentException("Volunteers and requests cannot be null.");
        }

        List<DispatchRequest> ordered = new ArrayList<>(requests);
        Collections.sort(ordered, new HardestFirstComparator(finder, volunteers));

        return finder.assignInOrder(ordered, volunteers);
    }
}
