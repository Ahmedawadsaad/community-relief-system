package relief.ui;

import relief.ReliefRequest;
import relief.allocation.AllocationLine;
import relief.allocation.AllocationPlan;
import relief.allocation.AllocationPolicy;
import relief.allocation.FairSharePolicy;
import relief.allocation.FifoPolicy;
import relief.allocation.UrgencyFirstPolicy;
import relief.app.ReliefOperations;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class AllocationPanel extends ReliefPanel {

    private final AllocationPolicy[] policies = {new FifoPolicy(), new UrgencyFirstPolicy(), new FairSharePolicy()};
    private final DefaultTableModel rows = Ui.model("Request", "Item", "In stock", "Beneficiary", "Urgency",
        "Still needed", "FIFO", "Urgency-first", "Fair-share");
    private final JComboBox<String> choice = new JComboBox<>(new String[]{"FIFO", "Urgency-first", "Fair-share"});
    private final JLabel summary = new JLabel(" ");

    AllocationPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);
        choice.setPrototypeDisplayValue("Urgency-first      ");
        choice.setSelectedIndex(1);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Approved requests compared under each policy. Policy to apply:"));
        top.add(choice);
        top.add(button("Reserve stock", Permission.ALLOCATE_STOCK, this::commit));
        top.add(button("Refresh comparison", null, () -> { }));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(Ui.table(rows)), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
    }

    @Override
    void refresh() {
        load(() -> {
            rows.setRowCount(0);
            if (!session.can(Permission.ALLOCATE_STOCK)) {
                summary.setText("Only coordinators can plan allocations.");
                return;
            }
            Map<Long, int[]> granted = new HashMap<>();
            List<AllocationPlan> base = ops.previewAllocation(policies[0]);
            for (int p = 0; p < policies.length; p++) {
                for (AllocationPlan plan : ops.previewAllocation(policies[p])) {
                    for (AllocationLine line : plan.getLines()) {
                        granted.computeIfAbsent(line.getRequest().id, k -> new int[3])[p] = line.getGranted();
                    }
                }
            }
            StringBuilder text = new StringBuilder("<html>");
            for (AllocationPlan plan : base) {
                int needed = 0;
                for (AllocationLine line : plan.getLines()) {
                    ReliefRequest r = line.getRequest();
                    int[] g = granted.get(r.id);
                    needed += r.outstanding();
                    rows.addRow(new Object[]{"#" + r.id, plan.getItemName(), plan.getAvailable(), r.beneficiary,
                        r.urgency, r.outstanding(), g[0], g[1], g[2]});
                }
                text.append(plan.getItemName()).append(": need ").append(needed).append(", have ")
                    .append(plan.getAvailable()).append(needed > plan.getAvailable() ? " <b>(shortage)</b>" : "")
                    .append(" &nbsp;&nbsp; ");
            }
            if (base.isEmpty()) text.append("No approved requests are waiting for stock.");
            summary.setText(text.append("</html>").toString());
        });
    }

    private void commit() throws Exception {
        AllocationPolicy policy = policies[choice.getSelectedIndex()];
        int ok = JOptionPane.showConfirmDialog(this, "Reserve stock now using " + policy.getName() + "?",
            "Confirm allocation", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        List<String> result = ops.commitAllocation(policy);
        JOptionPane.showMessageDialog(this, String.join("\n", result), "Allocation result",
            JOptionPane.INFORMATION_MESSAGE);
    }
}
