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

public class RequestsPanel extends ReliefPanel {
    private DefaultTableModel rows = Ui.model("ID", "Type", "Partner", "Beneficiary", "People",
        "Item", "Qty", "Allocated", "Urgency", "Status", "Reason / details", "Created");
    private JTable table = Ui.table(rows);

    private JComboBox<PartnerOrganization> partner = new JComboBox<>();
    private JComboBox<ReliefRequest.Type> type = new JComboBox<>(ReliefRequest.Type.values());
    private JComboBox<Urgency> urgency = new JComboBox<>(Urgency.values());
    private JTextField beneficiary = new JTextField(14);
    private JTextField household = new JTextField("1", 4);
    private JTextField item = new JTextField(14);
    private JTextField quantity = new JTextField("1", 4);
    private JTextField details = new JTextField(14);

    public RequestsPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);
        urgency.setSelectedItem(Urgency.MEDIUM);
        item.setToolTipText("Leave empty to use the standard kit for the request type");

        JPanel form = Ui.form("Partner", partner, "Type", type, "Beneficiary", beneficiary,
            "Household size", household, "Item (empty = standard kit)", item, "Quantity", quantity,
            "Urgency", urgency, "Details", details);
        JPanel side = new JPanel(new BorderLayout());
        side.add(Ui.titled("New assistance request", form), BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(0, 1, 4, 4));
        actions.add(button("Submit request", Permission.SUBMIT_REQUEST));
        actions.add(button("Import partner records...", Permission.SUBMIT_REQUEST));
        actions.add(button("Verify selected", Permission.REVIEW_REQUEST));
        actions.add(button("Approve selected", Permission.REVIEW_REQUEST));
        actions.add(button("Reject selected...", Permission.REVIEW_REQUEST));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(Ui.titled("Actions", actions), BorderLayout.NORTH);
        side.add(holder, BorderLayout.CENTER);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
    }

    @Override
    protected void loadData() throws Exception {
        Map<Long, String> names = new HashMap<>();
        Object chosen = partner.getSelectedItem();
        partner.removeAllItems();
        for (PartnerOrganization organization : ops.listPartners()) {
            names.put(organization.getId(), organization.getName());
            boolean mine = session.account().getRole() != Role.PARTNER_REP
                || organization.getId() == session.account().getPartnerId();
            if (mine && organization.isActive()) {
                partner.addItem(organization);
            }
        }
        if (chosen != null) {
            for (int i = 0; i < partner.getItemCount(); i++) {
                if (partner.getItemAt(i).getId() == ((PartnerOrganization) chosen).getId()) {
                    partner.setSelectedIndex(i);
                }
            }
        }
        rows.setRowCount(0);
        for (ReliefRequest request : ops.listRequests()) {
            String partnerName = "-";
            if (request.getPartnerId() != null) {
                partnerName = names.get(request.getPartnerId());
            }
            String note = request.getReason();
            if (note.isEmpty()) {
                note = request.getDetails();
            }
            rows.addRow(new Object[]{request.getId(), request.type(), partnerName, request.getBeneficiary(),
                request.getHouseholdSize(), request.getItemName(), request.getQuantity(), request.getAllocated(),
                request.getUrgency(), request.getStatus(), note, request.getCreatedAt()});
        }
    }

    @Override
    protected void buttonClicked(String name) throws Exception {
        if (name.equals("Submit request")) {
            submit();
        } else if (name.equals("Import partner records...")) {
            importRecords();
        } else if (name.equals("Verify selected")) {
            verify();
        } else if (name.equals("Approve selected")) {
            approve();
        } else if (name.equals("Reject selected...")) {
            reject();
        }
    }

    private void submit() throws Exception {
        PartnerOrganization selected = (PartnerOrganization) partner.getSelectedItem();
        Long partnerId = null;
        if (selected != null) {
            partnerId = selected.getId();
        }
        RequestData data = new RequestData(partnerId, beneficiary.getText(), details.getText(),
            (Urgency) urgency.getSelectedItem(), Ui.number(household, "Household size"), item.getText(),
            Ui.number(quantity, "Quantity"));
        ReliefRequest saved = ops.submitRequest((ReliefRequest.Type) type.getSelectedItem(), data);
        beneficiary.setText("");
        details.setText("");
        item.setText("");
        JOptionPane.showMessageDialog(this, "Request #" + saved.getId() + " submitted for " + saved.getItemName() + ".");
    }

    private void importRecords() throws Exception {
        PartnerOrganization selected = (PartnerOrganization) partner.getSelectedItem();
        if (selected == null) {
            throw new IllegalArgumentException("Choose a partner first.");
        }
        if (selected.getFormat() == PartnerOrganization.RecordFormat.MANUAL) {
            throw new IllegalArgumentException(selected.getName() + " sends requests manually. Use the form instead.");
        }
        JTextArea text = new JTextArea(PartnerRecordSources.sample(selected.getFormat()), 12, 60);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        int answer = JOptionPane.showConfirmDialog(this, new JScrollPane(text),
            "Paste " + selected.getFormat() + " records from " + selected.getName(), JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        List<String> result = ops.importPartnerRecords(selected.getId(), text.getText());
        JOptionPane.showMessageDialog(this, String.join("\n", result), "Import result", JOptionPane.INFORMATION_MESSAGE);
    }

    private void verify() throws Exception {
        long id = (Long) Ui.selected(table, "request");
        String result = ops.verifyRequest(id);
        String message;
        if (result.equals("OK")) {
            message = "Request #" + id + " passes all checks (required fields, partner, eligibility, duplicates).";
        } else {
            message = "Request #" + id + " has a problem:\n" + result;
        }
        JOptionPane.showMessageDialog(this, message);
    }

    private void approve() throws Exception {
        ops.approveRequest((Long) Ui.selected(table, "request"));
    }

    private void reject() throws Exception {
        long id = (Long) Ui.selected(table, "request");
        ops.rejectRequest(id, Ui.ask(this, "Reason for rejecting request #" + id + ":"));
    }
}
