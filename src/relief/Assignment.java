package relief;

public final class Assignment {
    private final long id;
    private final long requestId;
    private AssignmentState state = new PendingState();
    private Volunteer volunteer;

    public Assignment(long id, long requestId) {
        if (id <= 0 || requestId <= 0) {
            throw new IllegalArgumentException("IDs must be positive.");
        }
        this.id = id;
        this.requestId = requestId;
    }

    public void assignTo(Volunteer volunteer) {
        state.assignTo(this, volunteer);
    }

    public void start() {
        state.start(this);
    }

    public void complete() {
        state.complete(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public long getId() {
        return id;
    }

    public long getRequestId() {
        return requestId;
    }

    public String getStatus() {
        return state.getName();
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    void setState(AssignmentState state) {
        this.state = state;
    }

    void setVolunteer(Volunteer volunteer) {
        this.volunteer = volunteer;
    }
}