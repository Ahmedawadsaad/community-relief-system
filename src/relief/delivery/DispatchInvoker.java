package relief.delivery;

import relief.audit.AuditLog;

public class DispatchInvoker {

    private final AuditLog auditLog;

    public DispatchInvoker(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void run(DispatchCommand command, String actor) throws Exception {
        try {
            command.execute();
            auditLog.record(actor, command.describe(), "DONE");
        } catch (Exception e) {
            auditLog.record(actor, command.describe(), "REFUSED: " + e.getMessage());
            throw e;
        }
    }
}
