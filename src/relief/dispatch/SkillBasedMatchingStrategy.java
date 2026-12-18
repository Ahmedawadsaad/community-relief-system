package relief.dispatch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SkillBasedMatchingStrategy implements MatchingStrategy {

    @Override
    public Map<DispatchRequest, Volunteer> match(
            List<Volunteer> volunteers,
            List<DispatchRequest> requests) {

        if (volunteers == null || requests == null) {
            throw new IllegalArgumentException(
                    "Volunteers and requests cannot be null."
            );
        }

        Map<DispatchRequest, Volunteer> assignments =
                new LinkedHashMap<>();

        Set<String> assignedVolunteerIds = new HashSet<>();

        // Copy requests so we don't modify the original list.
        List<DispatchRequest> orderedRequests =
                new ArrayList<>(requests);

        // Prioritize requests with fewer eligible volunteers.
        // If tied, prioritize higher urgency.
        orderedRequests.sort(
                Comparator
                        .comparingInt(
                                (DispatchRequest request) ->
                                        countEligibleVolunteers(
                                                request, volunteers
                                        )
                        )
                        .thenComparingInt(
                                request -> request.getUrgency().ordinal()
                        )
                        .thenComparing(
                                DispatchRequest::getRequestId
                        )
        );

        // Assign the best available volunteer to each request.
        for (DispatchRequest request : orderedRequests) {

            List<Volunteer> candidates = new ArrayList<>();

            for (Volunteer volunteer : volunteers) {

                if (volunteer.isAvailable()
                        && !assignedVolunteerIds.contains(
                                volunteer.getId()
                        )
                        && volunteer.getSkills().containsAll(
                                request.getRequiredSkills()
                        )) {

                    candidates.add(volunteer);
                }
            }

            // Prefer volunteers with fewer extra skills.
            candidates.sort(
        Comparator
                .comparingInt(
                        (Volunteer volunteer) ->
                                volunteer.getSkills().size()
                                - request.getRequiredSkills().size()
                )
                .thenComparing(Volunteer::getName)
                .thenComparing(Volunteer::getId)
);

            if (!candidates.isEmpty()) {

                Volunteer selectedVolunteer = candidates.get(0);

                assignments.put(request, selectedVolunteer);

                assignedVolunteerIds.add(
                        selectedVolunteer.getId()
                );
            }
        }

        return assignments;
    }

    // Count volunteers who are available and have all required skills.
    private int countEligibleVolunteers(
            DispatchRequest request,
            List<Volunteer> volunteers) {

        int count = 0;

        for (Volunteer volunteer : volunteers) {

            if (volunteer.isAvailable()
                    && volunteer.getSkills().containsAll(
                            request.getRequiredSkills()
                    )) {

                count++;
            }
        }

        return count;
    }
}