package relief.dispatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MatchingEngine {

    private final VolunteerMatchingService matchingService;

    public MatchingEngine(VolunteerMatchingService matchingService) {

        if (matchingService == null) {
            throw new IllegalArgumentException(
                    "Matching service cannot be null."
            );
        }

        this.matchingService = matchingService;
    }

    // Execute the matching process
    public MatchingResult runMatching(
            List<Volunteer> volunteers,
            List<DispatchRequest> requests) {

        return matchingService.assignVolunteers(
                volunteers,
                requests
        );
    }

    // Convert matching results into assignment objects
    public List<VolunteerAssignment> createAssignments(
            MatchingResult result) {

        if (result == null) {
            throw new IllegalArgumentException(
                    "Matching result cannot be null."
            );
        }

        List<VolunteerAssignment> assignments =
                new ArrayList<>();

        int counter = 1;

        for (Map.Entry<DispatchRequest, Volunteer> entry
                : result.getAssignments().entrySet()) {

            String assignmentId = String.format("A%03d", counter++);

            VolunteerAssignment assignment =
                    new VolunteerAssignment(
                            assignmentId,
                            entry.getValue(),
                            entry.getKey()
                    );

            assignments.add(assignment);
        }

        return Collections.unmodifiableList(assignments);
    }
}