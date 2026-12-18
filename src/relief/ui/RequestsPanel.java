package relief.ui;

import relief.ReliefRequest;
import relief.RequestData;
import relief.app.ReliefOperations;
import relief.dispatch.Urgency;
import relief.intake.PartnerRecordSources;
import relief.people.PartnerOrganization;
import relief.people.Permission;
import relief.people.Role;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class RequestsPanel extends ReliefPanel {

    private final DefaultTableModel rows = Ui.model("ID", "Type", "Partner", "Beneficiary", "People",
        "Item", "Qty", "Allocated", "Urgency", "Status", "Reason / details", "Created");
    private final JTable table = Ui.table(rows);

    private final JComboBox<PartnerOrganization> partner = new JComboBox<>();
    private final JComboBox<ReliefRequest.Type> type = new JComboBox<>(ReliefRequest.Type.values());
    private final JComboBox<Urgency> urgency = new JComboBox<>(Urgency.values());
    private final JTextField beneficiary = new JTextField(14);
    private final JTextField household = new JTextField("1", 4);
    private final JTextField item = new JTextField(14);
    private final JTextField quantity = new JTextField("1", 4);
    private final JTextField details = new JTextField(14);

    RequestsPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);
        urgency.setSelectedItem(Urgency.MEDIUM);
        item.setToolTipText("Leave empty to use the standard kit for the request type");

        JPanel form = Ui.form("Partner", partner, "Type", type, "Beneficiary", beneficiary,
            "Household size", household, "Item (empty = standard kit)", item, "Quantity", quantity,
            "Urgency", urgency, "Details", details);
        JPanel side = new JPanel(new BorderLayout());
        side.add(Ui.titled("New assistance request", form), BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(0, 1, 4, 4));
        actions.add(button("Submit request", Permission.SUBMIT_REQUEST, this::submit));
        actions.add(button("Import partner records...", Permission.SUBMIT_REQUEST, this::importRecords));
        actions.add(button("Verify selected", Permission.REVIEW_REQUEST, this::verify));
        actions.add(button("Approve selected", Permission.REVIEW_REQUEST, this::approve));
        actions.add(button("Reject selected...", Permission.REVIEW_REQUEST, this::reject));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(Ui.titled("Actions", actions), BorderLayout.NORTH);
        side.add(holder, BorderLayout.CENTER);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
    }

    @Override
    void refresh() {
        load(() -> {
            Map<Long, String> names = new HashMap<>();
            Object chosen = partner.getSelectedItem();
            partner.removeAllItems();
            for (PartnerOrganization p : ops.listPartners()) {
                names.put(p.getId(), p.getName());
                boolean mine = session.account().getRole() != Role.PARTNER_REP
                    || p.getId() == session.account().getPartnerId();
                if (mine && p.isActive()) partner.addItem(p);
            }
            if (chosen != null) {
                for (int i = 0; i < partner.getItemCount(); i++) {
                    if (partner.getItemAt(i).getId() == ((PartnerOrganization) chosen).getId()) partner.setSelectedIndex(i);
                }
            }

            rows.setRowCount(0);
            for (ReliefRequest r : ops.listRequests()) {
                String note = r.reason.isEmpty() ? r.details : r.reason;
                rows.addRow(new Object[]{r.id, r.type(), r.partnerId == null ? "-" : names.get(r.partnerId),
                    r.beneficiary, r.householdSize, r.itemName, r.quantity, r.allocated, r.urgency,
                    r.status, note, r.createdAt});
            }
        });
    }

    private void submit() throws Exception {
        PartnerOrganization p = (PartnerOrganization) partner.getSelectedItem();
        RequestData data = new RequestData(p == null ? null : p.getId(), beneficiary.getText(), details.getText(),
            (Urgency) urgency.getSelectedItem(), Ui.number(household, "Household size"), item.getText(),
            Ui.number(quantity, "Quantity"));
        ReliefRequest saved = ops.submitRequest((ReliefRequest.Type) type.getSelectedItem(), data);
        beneficiary.setText("");
        details.setText("");
        item.setText("");
        JOptionPane.showMessageDialog(this, "Request #" + saved.id + " submitted for " + saved.itemName + ".");
    }

    private void importRecords() throws Exception {
        PartnerOrganization p = (PartnerOrganization) partner.getSelectedItem();
        if (p == null) throw new IllegalArgumentException("Choose a partner first.");
        if (p.getFormat() == PartnerOrganization.RecordFormat.MANUAL) {
            throw new IllegalArgumentException(p.getName() + " sends requests manually. Use the form instead.");
        }
        JTextArea text = new JTextArea(PartnerRecordSources.sample(p.getFormat()), 12, 60);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        int answer = JOptionPane.showConfirmDialog(this, new JScrollPane(text),
            "Paste " + p.getFormat() + " records from " + p.getName(), JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;
        List<String> result = ops.importPartnerRecords(p.getId(), text.getText());
        JOptionPane.showMessageDialog(this, String.join("\n", result), "Import result", JOptionPane.INFORMATION_MESSAGE);
    }

    private void verify() throws Exception {
        long id = (Long) Ui.selected(table, "request");
        String result = ops.verifyRequest(id);
        JOptionPane.showMessageDialog(this, result.equals("OK")
            ? "Request #" + id + " passes all checks (required fields, partner, eligibility, duplicates)."
            : "Request #" + id + " has a problem:\n" + result);
    }

    private void approve() throws Exception {
        ops.approveRequest((Long) Ui.selected(table, "request"));
    }

    private void reject() throws Exception {
        long id = (Long) Ui.selected(table, "request");
        ops.rejectRequest(id, Ui.ask(this, "Reason for rejecting request #" + id + ":"));
    }
}
