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
import java.util.List;

public class AllocationPanel extends ReliefPanel {
    private AllocationPolicy[] policies = {new FifoPolicy(), new UrgencyFirstPolicy(), new FairSharePolicy()};
    private DefaultTableModel rows = Ui.model("Request", "Item", "In stock", "Beneficiary", "Urgency",
        "Still needed", "FIFO", "Urgency-first", "Fair-share");
    private JComboBox<String> choice = new JComboBox<>(new String[]{"FIFO", "Urgency-first", "Fair-share"});
    private JLabel summary = new JLabel(" ");

    public AllocationPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);
        choice.setPrototypeDisplayValue("Urgency-first      ");
        choice.setSelectedIndex(1);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Approved requests compared under each policy. Policy to apply:"));
        top.add(choice);
        top.add(button("Reserve stock", Permission.ALLOCATE_STOCK));
        top.add(button("Refresh comparison", null));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(Ui.table(rows)), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
    }

    @Override
    protected void loadData() throws Exception {
        rows.setRowCount(0);
        if (!session.can(Permission.ALLOCATE_STOCK)) {
            summary.setText("Only coordinators can plan allocations.");
            return;
        }

        List<AllocationPlan> fifo = ops.previewAllocation(policies[0]);
        List<AllocationPlan> urgent = ops.previewAllocation(policies[1]);
        List<AllocationPlan> fair = ops.previewAllocation(policies[2]);

        String text = "";
        for (AllocationPlan plan : fifo) {
            int needed = 0;
            for (AllocationLine line : plan.getLines()) {
                ReliefRequest request = line.getRequest();
                needed += request.outstanding();
                rows.addRow(new Object[]{"#" + request.getId(), plan.getItemName(), plan.getAvailable(),
                    request.getBeneficiary(), request.getUrgency(), request.outstanding(),
                    line.getGranted(), findGranted(urgent, request), findGranted(fair, request)});
            }
            text += plan.getItemName() + ": need " + needed + ", have " + plan.getAvailable();
            if (needed > plan.getAvailable()) {
                text += " <b>(shortage)</b>";
            }
            text += " &nbsp;&nbsp; ";
        }
        if (fifo.isEmpty()) {
            text = "No approved requests are waiting for stock.";
        }
        summary.setText("<html>" + text + "</html>");
    }

    private int findGranted(List<AllocationPlan> plans, ReliefRequest request) {
        for (AllocationPlan plan : plans) {
            for (AllocationLine line : plan.getLines()) {
                if (line.getRequest().getId() == request.getId()) {
                    return line.getGranted();
                }
            }
        }
        return 0;
    }

    @Override
    protected void buttonClicked(String name) throws Exception {
        if (name.equals("Reserve stock")) {
            commit();
        }
    }

    private void commit() throws Exception {
        AllocationPolicy policy = policies[choice.getSelectedIndex()];
        int ok = JOptionPane.showConfirmDialog(this, "Reserve stock now using " + policy.getName() + "?",
            "Confirm allocation", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        List<String> result = ops.commitAllocation(policy);
        JOptionPane.showMessageDialog(this, String.join("\n", result), "Allocation result",
            JOptionPane.INFORMATION_MESSAGE);
    }
}
