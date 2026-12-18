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
            throw new IllegalArgumentException(
                    "Matching strategy cannot be null."
            );
        }

        this.strategy = strategy;
    }

    public MatchingResult assignVolunteers(
            List<Volunteer> volunteers,
            List<DispatchRequest> requests) {

        Map<DispatchRequest, Volunteer> assignments =
                strategy.match(volunteers, requests);

        return new MatchingResult(assignments, requests);
    }
}