package relief.dispatch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VolunteerFinder {
    public boolean isSuitable(Volunteer volunteer, DispatchRequest request) {
        return volunteer.isAvailable() && volunteer.getSkills().containsAll(request.getRequiredSkills());
    }

    public int countSuitable(List<Volunteer> volunteers, DispatchRequest request) {
        int count = 0;
        for (Volunteer volunteer : volunteers) {
            if (isSuitable(volunteer, request)) {
                count++;
            }
        }
        return count;
    }

    public Map<DispatchRequest, Volunteer> assignInOrder(List<DispatchRequest> requests, List<Volunteer> volunteers) {
        Map<DispatchRequest, Volunteer> assignments = new LinkedHashMap<>();
        List<String> usedIds = new ArrayList<>();
        for (DispatchRequest request : requests) {
            Volunteer best = findBest(volunteers, request, usedIds);
            if (best != null) {
                assignments.put(request, best);
                usedIds.add(best.getId());
            }
        }
        return assignments;
    }

    private Volunteer findBest(List<Volunteer> volunteers, DispatchRequest request, List<String> usedIds) {
        Volunteer best = null;
        for (Volunteer volunteer : volunteers) {
            if (isSuitable(volunteer, request) && !usedIds.contains(volunteer.getId())) {
                if (best == null || isBetter(volunteer, best)) {
                    best = volunteer;
                }
            }
        }
        return best;
    }

    private boolean isBetter(Volunteer volunteer, Volunteer best) {
        int skills = volunteer.getSkills().size();
        int bestSkills = best.getSkills().size();
        if (skills != bestSkills) {
            return skills < bestSkills;
        }
        if (!volunteer.getName().equals(best.getName())) {
            return volunteer.getName().compareTo(best.getName()) < 0;
        }
        return volunteer.getId().compareTo(best.getId()) < 0;
    }
}
