package relief.ui;

import relief.app.ReliefOperations;
import relief.audit.AuditEntry;
import relief.delivery.Delivery;
import relief.dispatch.MatchingStrategy;
import relief.dispatch.SkillBasedMatchingStrategy;
import relief.dispatch.UrgencyFirstMatchingStrategy;
import relief.dispatch.Volunteer;
import relief.people.DutyRole;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DispatchPanel extends ReliefPanel {
    private DefaultTableModel deliveries = Ui.model("ID", "Request", "Item", "Qty", "Status",
        "Volunteer", "Pickup", "Attempt", "Note");
    private DefaultTableModel audit = Ui.model("When", "Who", "Action", "Outcome");
    private JTable table = Ui.table(deliveries);
    private JComboBox<String> matching = new JComboBox<>(new String[]{"Skill-based", "Urgency-first"});

    public DispatchPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Matching:"));
        top.add(matching);
        top.add(button("Auto-assign volunteers", Permission.ASSIGN_DISPATCH));
        top.add(button("Assign...", Permission.ASSIGN_DISPATCH));
        top.add(button("Schedule pickup...", Permission.ASSIGN_DISPATCH));
        top.add(button("Confirm pickup", Permission.UPDATE_DELIVERY));
        top.add(button("Confirm handoff...", Permission.UPDATE_DELIVERY));
        top.add(button("Report failure...", Permission.UPDATE_DELIVERY));
        top.add(button("Retry", Permission.ASSIGN_DISPATCH));
        top.add(button("Cancel...", Permission.ASSIGN_DISPATCH));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            Ui.titled("Deliveries", new JScrollPane(table)),
            Ui.titled("Audit trail of dispatch actions and decisions", new JScrollPane(Ui.table(audit))));
        split.setResizeWeight(0.6);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    @Override
    protected void loadData() throws Exception {
        deliveries.setRowCount(0);
        for (Delivery delivery : ops.listDeliveries()) {
            String volunteerName = "-";
            if (delivery.getVolunteer() != null) {
                volunteerName = delivery.getVolunteer().getName();
            }
            deliveries.addRow(new Object[]{delivery.getId(), "#" + delivery.getRequestId(), delivery.getItemName(),
                delivery.getQuantity(), delivery.getStatus(), volunteerName, delivery.getPickupTime(),
                delivery.getAttempts(), delivery.getNote()});
        }
        audit.setRowCount(0);
        if (session.can(Permission.ASSIGN_DISPATCH)) {
            for (AuditEntry entry : ops.auditLog()) {
                audit.addRow(new Object[]{entry.getTime(), entry.getActor(), entry.getAction(), entry.getOutcome()});
            }
        }
    }

    @Override
    protected void buttonClicked(String name) throws Exception {
        if (name.equals("Auto-assign volunteers")) {
            autoAssign();
        } else if (name.equals("Assign...")) {
            assign();
        } else if (name.equals("Schedule pickup...")) {
            schedule();
        } else if (name.equals("Confirm pickup")) {
            pickup();
        } else if (name.equals("Confirm handoff...")) {
            handoff();
        } else if (name.equals("Report failure...")) {
            fail();
        } else if (name.equals("Retry")) {
            retry();
        } else if (name.equals("Cancel...")) {
            cancel();
        }
    }

    private long selected() {
        return (Long) Ui.selected(table, "delivery");
    }

    private void autoAssign() throws Exception {
        MatchingStrategy strategy;
        if (matching.getSelectedIndex() == 0) {
            strategy = new SkillBasedMatchingStrategy();
        } else {
            strategy = new UrgencyFirstMatchingStrategy();
        }
        List<String> result = ops.autoAssign(strategy);
        JOptionPane.showMessageDialog(this, String.join("\n", result));
    }

    private void assign() throws Exception {
        long id = selected();
        List<Volunteer> free = new ArrayList<>();
        for (Volunteer volunteer : ops.listVolunteers()) {
            if (volunteer.isAvailable() && volunteer.hasDuty(DutyRole.DISPATCH)) {
                free.add(volunteer);
            }
        }
        if (free.isEmpty()) {
            throw new IllegalStateException("No dispatch volunteer is free right now.");
        }
        Volunteer volunteer = (Volunteer) JOptionPane.showInputDialog(this, "Volunteer for delivery #" + id + ":",
            "Assign volunteer", JOptionPane.PLAIN_MESSAGE, null, free.toArray(), free.get(0));
        if (volunteer != null) {
            ops.assignVolunteer(id, volunteer.getId());
        }
    }

    private void schedule() throws Exception {
        long id = selected();
        String suggestion = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String time = (String) JOptionPane.showInputDialog(this, "Pickup time (yyyy-MM-dd HH:mm):",
            "Schedule pickup", JOptionPane.PLAIN_MESSAGE, null, null, suggestion);
        if (time != null) {
            ops.schedulePickup(id, time);
        }
    }

    private void pickup() throws Exception {
        ops.confirmPickup(selected());
    }

    private void handoff() throws Exception {
        long id = selected();
        ops.confirmHandoff(id, Ui.ask(this, "Who received delivery #" + id + "?"));
    }

    private void fail() throws Exception {
        long id = selected();
        ops.reportFailure(id, Ui.ask(this, "Why did delivery #" + id + " fail?"));
    }

    private void retry() throws Exception {
        ops.retryDelivery(selected());
    }

    private void cancel() throws Exception {
        long id = selected();
        ops.cancelDelivery(id, Ui.ask(this, "Reason for cancelling delivery #" + id + " (stock will be returned):"));
    }
}
