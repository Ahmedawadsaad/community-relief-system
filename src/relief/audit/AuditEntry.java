package relief.audit;

public final class AuditEntry {
    public final long id;
    public final String time, actor, action, outcome;

    public AuditEntry(long id, String time, String actor, String action, String outcome) {
        this.id = id;
        this.time = time;
        this.actor = actor;
        this.action = action;
        this.outcome = outcome;
    }
}
