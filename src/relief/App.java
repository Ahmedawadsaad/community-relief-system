package relief;

import relief.dispatch.DispatchDemo;
import relief.donations.DonationRepository;
import relief.donations.DonationService;
import relief.notify.NotificationsReportsPanel;
import relief.notify.PartnerNotifier;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;
import relief.notify.ReportService;
import relief.notify.ShortageEscalator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.Arrays;

public final class App {
    private final ReliefRequestFacade facade;
    private final JFrame frame = new JFrame("Community Relief | Requests");
    private final JComboBox<ReliefRequest.Type> type = new JComboBox<>(ReliefRequest.Type.values());
    private final JTextField name = new JTextField(16);
    private final JTextField details = new JTextField(24);
    private final DefaultTableModel rows = new DefaultTableModel(
        new String[]{"ID", "Type", "Beneficiary", "Details", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(rows);

    App(ReliefRequestFacade facade) throws SQLException {
        this.facade = facade;
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Request type")); form.add(type);
        form.add(new JLabel("Beneficiary")); form.add(name);
        form.add(new JLabel("Request details")); form.add(details);
        JButton submit = new JButton("Submit request");
        JButton process = new JButton("Process selected request");
        JButton dispatch = new JButton("Volunteer Matching & Dispatch");
        JPanel actions = new JPanel();

actions.add(submit);
actions.add(process);
actions.add(dispatch);
dispatch.addActionListener(e -> {
    new DispatchDemo();
});
        submit.addActionListener(e -> execute(() -> {
            facade.submitRequest((ReliefRequest.Type) type.getSelectedItem(), name.getText(), details.getText());
            name.setText(""); details.setText("");
        }));
        process.addActionListener(e -> execute(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a request first.");
            facade.processRequest((Long) table.getValueAt(row, 0));
        }));
        frame.add(form, BorderLayout.NORTH);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.add(actions, BorderLayout.SOUTH);
        refresh();
    }

    private void refresh() throws SQLException {
        java.util.List<ReliefRequest> requests = facade.listRequests();
        rows.setRowCount(0);
        for (ReliefRequest r : requests)
            rows.addRow(new Object[]{r.id, r.type(), r.beneficiary, r.details, r.status});
    }

    private interface Action { void run() throws SQLException; }
    private void execute(Action action) {
        try { action.run(); refresh(); }
        catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(frame, e.getMessage(), "Request", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ReliefEventPublisher publisher = new ReliefEventPublisher();

                // Partner notifications: partner-facing events only.
                PartnerNotifier partnerNotifier = new PartnerNotifier(Arrays.asList(
                    ReliefEvent.Kind.REQUEST_SUBMITTED,
                    ReliefEvent.Kind.REQUEST_PROCESSED,
                    ReliefEvent.Kind.DONATION_RECEIVED,
                    ReliefEvent.Kind.DELIVERY_DONE));
                publisher.subscribe(partnerNotifier);

                // Escalate when an item falls to 5 or fewer.
                ShortageEscalator escalator = new ShortageEscalator(5);
                publisher.subscribe(escalator);

                java.nio.file.Path db = Paths.get("relief.db");
                ReliefRequestFacade facade = new ReliefRequestFacade(db, publisher);

                InventoryService inventory =
                    new InventoryService(new InventoryRepository(db));
                DonationService donations =
                    new DonationService(new DonationRepository(db), inventory, publisher);

                ReportService reports = new ReportService(
                    inventory, facade, publisher, partnerNotifier, escalator);

                App app = new App(facade);
                JTabbedPane tabs = new JTabbedPane();
                tabs.addTab("Requests", app.frame.getContentPane());
                tabs.addTab("Notifications & Reports",
                    new NotificationsReportsPanel(reports));
                JFrame outer = new JFrame("Community Relief System");
                outer.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                outer.add(tabs);
                outer.setSize(920, 560);
                outer.setLocationRelativeTo(null);
                outer.setVisible(true);
            } catch (SQLException e) { JOptionPane.showMessageDialog(null, e.getMessage()); }
        });
    }
}
