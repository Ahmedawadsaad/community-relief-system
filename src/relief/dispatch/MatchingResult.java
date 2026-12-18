package relief.dispatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MatchingResult {

    private final Map<DispatchRequest, Volunteer> assignments;
    private final List<DispatchRequest> unassignedRequests;

    public MatchingResult(
            Map<DispatchRequest, Volunteer> assignments,
            List<DispatchRequest> allRequests) {

        if (assignments == null || allRequests == null) {
            throw new IllegalArgumentException(
                    "Assignments and requests cannot be null."
            );
        }

        this.assignments = new LinkedHashMap<>(assignments);

        this.unassignedRequests = new ArrayList<>();

        for (DispatchRequest request : allRequests) {
            if (!this.assignments.containsKey(request)) {
                this.unassignedRequests.add(request);
            }
        }
    }

    public Map<DispatchRequest, Volunteer> getAssignments() {
        return Collections.unmodifiableMap(assignments);
    }

    public List<DispatchRequest> getUnassignedRequests() {
        return Collections.unmodifiableList(unassignedRequests);
    }

    public int getAssignedCount() {
        return assignments.size();
    }

    public int getUnassignedCount() {
        return unassignedRequests.size();
    }

    public void displayResults() {

        System.out.println("\n========== MATCHING RESULTS ==========");

        for (Map.Entry<DispatchRequest, Volunteer> entry
                : assignments.entrySet()) {

            System.out.println(
                    "Request: " + entry.getKey().getDescription()
            );

            System.out.println(
                    "Volunteer: " + entry.getValue().getName()
            );

            System.out.println("Status: ASSIGNED");
            System.out.println("--------------------------------------");
        }

        for (DispatchRequest request : unassignedRequests) {

            System.out.println(
                    "Request: " + request.getDescription()
            );

            System.out.println("Volunteer: None");
            System.out.println("Status: UNASSIGNED");
            System.out.println("--------------------------------------");
        }

        System.out.println("Total Assigned: " + getAssignedCount());
        System.out.println("Total Unassigned: " + getUnassignedCount());

        System.out.println("======================================");
    }
}