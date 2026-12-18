package relief.dispatch;

import java.util.List;
import java.util.Map;

public class VolunteerMatchingService {
    private MatchingStrategy strategy;

    public VolunteerMatchingService(MatchingStrategy strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(MatchingStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Matching strategy cannot be null.");
        }

        this.strategy = strategy;
    }

    public Map<DispatchRequest, Volunteer> assignVolunteers(List<Volunteer> volunteers, List<DispatchRequest> requests) {
        return strategy.match(volunteers, requests);
    }
}
