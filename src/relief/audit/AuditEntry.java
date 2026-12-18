package relief.audit;

public class AuditEntry {
    private long id;
    private String time;
    private String actor;
    private String action;
    private String outcome;

    public AuditEntry(long id, String time, String actor, String action, String outcome) {
        this.id = id;
        this.time = time;
        this.actor = actor;
        this.action = action;
        this.outcome = outcome;
    }

    public long getId() {
        return id;
    }

    public String getTime() {
        return time;
    }

    public String getActor() {
        return actor;
    }

    public String getAction() {
        return action;
    }

    public String getOutcome() {
        return outcome;
    }
}
