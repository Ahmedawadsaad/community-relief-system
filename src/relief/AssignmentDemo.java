package relief;

public final class AssignmentDemo {
    public static void main(String[] args) {
        VolunteerRegistry registry = new VolunteerRegistry();
        Volunteer volunteer =
            registry.registerVolunteer(1L, "Amina Example");

        Assignment assignment = new Assignment(101L, 9001L);

        printStatus(assignment);
        assignment.assignTo(volunteer);
        printStatus(assignment);
        assignment.start();
        printStatus(assignment);
        assignment.complete();
        printStatus(assignment);

        try {
            assignment.start();
        } catch (IllegalStateException e) {
            System.out.println("Invalid transition rejected: " + e.getMessage());
        }

        System.out.println("Volunteer available: " + volunteer.isAvailable());
    }

    private static void printStatus(Assignment assignment) {
        System.out.println("Assignment " + assignment.getId()
            + " status: " + assignment.getStatus());
    }
}