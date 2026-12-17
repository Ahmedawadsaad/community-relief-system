package relief;

public interface AssignmentState {
    String getName();

    void assignTo(Assignment assignment, Volunteer volunteer);

    void start(Assignment assignment);

    void complete(Assignment assignment);

    void cancel(Assignment assignment);
}

abstract class BaseAssignmentState implements AssignmentState {
    private IllegalStateException invalid(String action) {
        return new IllegalStateException(
            "Cannot " + action + " an assignment in the " + getName() + " state.");
    }

    @Override
    public void assignTo(Assignment assignment, Volunteer volunteer) {
        throw invalid("assign");
    }

    @Override
    public void start(Assignment assignment) {
        throw invalid("start");
    }

    @Override
    public void complete(Assignment assignment) {
        throw invalid("complete");
    }

    @Override
    public void cancel(Assignment assignment) {
        throw invalid("cancel");
    }

    protected void releaseVolunteer(Assignment assignment) {
        Volunteer volunteer = assignment.getVolunteer();
        if (volunteer != null) {
            volunteer.setAvailable(true);
        }
    }
}

final class PendingState extends BaseAssignmentState {
    @Override
    public String getName() {
        return "Pending";
    }

    @Override
    public void assignTo(Assignment assignment, Volunteer volunteer) {
        if (volunteer == null) {
            throw new IllegalArgumentException("Volunteer is required.");
        }
        if (!volunteer.isAvailable()) {
            throw new IllegalStateException("Volunteer is not available.");
        }

        assignment.setVolunteer(volunteer);
        volunteer.setAvailable(false);
        assignment.setState(new AssignedState());
    }

    @Override
    public void cancel(Assignment assignment) {
        assignment.setState(new CancelledState());
    }
}

final class AssignedState extends BaseAssignmentState {
    @Override
    public String getName() {
        return "Assigned";
    }

    @Override
    public void start(Assignment assignment) {
        assignment.setState(new InProgressState());
    }

    @Override
    public void cancel(Assignment assignment) {
        releaseVolunteer(assignment);
        assignment.setVolunteer(null);
        assignment.setState(new CancelledState());
    }
}

final class InProgressState extends BaseAssignmentState {
    @Override
    public String getName() {
        return "In Progress";
    }

    @Override
    public void complete(Assignment assignment) {
        releaseVolunteer(assignment);
        assignment.setState(new CompletedState());
    }

    @Override
    public void cancel(Assignment assignment) {
        releaseVolunteer(assignment);
        assignment.setVolunteer(null);
        assignment.setState(new CancelledState());
    }
}

final class CompletedState extends BaseAssignmentState {
    @Override
    public String getName() {
        return "Completed";
    }
}

final class CancelledState extends BaseAssignmentState {
    @Override
    public String getName() {
        return "Cancelled";
    }
}