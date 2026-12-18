package relief.dispatch;

public class VolunteerAssignment {

    private final String assignmentId;
    private final Volunteer volunteer;
    private final DispatchRequest request;

    public VolunteerAssignment(
            String assignmentId,
            Volunteer volunteer,
            DispatchRequest request) {

        if (assignmentId == null || assignmentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Assignment ID is required."
            );
        }

        if (volunteer == null || request == null) {
            throw new IllegalArgumentException(
                    "Volunteer and request are required."
            );
        }

        this.assignmentId = assignmentId;
        this.volunteer = volunteer;
        this.request = request;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public DispatchRequest getRequest() {
        return request;
    }

    public void displayAssignment() {

        System.out.println("Assignment ID: " + assignmentId);

        System.out.println(
                "Volunteer: " + volunteer.getName()
        );

        System.out.println(
                "Request: " + request.getDescription()
        );

        System.out.println(
                "Urgency: " + request.getUrgency()
        );

        System.out.println("-----------------------------");
    }
}