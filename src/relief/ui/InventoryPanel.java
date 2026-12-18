package relief.ui;

import relief.InventoryComponent;
import relief.StockItem;
import relief.Warehouse;
import relief.app.ReliefOperations;
import relief.donations.Donation;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;

class InventoryPanel extends ReliefPanel {

    private final DefaultTableModel donations = Ui.model("ID", "Donor", "Item", "Qty", "Expires", "Received", "Status");
    private final DefaultTableModel stock = Ui.model("ID", "Item", "Quantity", "Location");
    private final JTable donationTable = Ui.table(donations);
    private final JTable stockTable = Ui.table(stock);
    private final JTree tree = new JTree(new DefaultMutableTreeNode("Inventory"));

    private final JTextField donor = new JTextField(14);
    private final JTextField item = new JTextField(14);
    private final JTextField quantity = new JTextField(5);
    private final JTextField expires = new JTextField(10);

    private final JTextField warehouse = new JTextField("Main Warehouse", 12);
    private final JTextField section = new JTextField(10);
    private final JTextField location = new JTextField(10);
    private final JTextField stockItem = new JTextField(12);
    private final JTextField stockQty = new JTextField(5);

    InventoryPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);

        expires.setToolTipText("yyyy-mm-dd, leave empty if it does not expire");
        JPanel donationForm = Ui.form("Donor", donor, "Item", item, "Quantity", quantity, "Expires (yyyy-mm-dd)", expires);
        JPanel donationSide = new JPanel(new BorderLayout());
        donationSide.add(donationForm, BorderLayout.NORTH);
        donationSide.add(Ui.buttons(
            button("Record delivery", Permission.RECORD_DONATION, this::recordDonation),
            button("Verify into stock", Permission.MANAGE_INVENTORY, this::verify),
            button("Reject", Permission.MANAGE_INVENTORY, this::reject)), BorderLayout.SOUTH);
        JPanel donationBox = new JPanel(new BorderLayout(6, 6));
        donationBox.add(new JScrollPane(donationTable), BorderLayout.CENTER);
        donationBox.add(donationSide, BorderLayout.EAST);

        JPanel stockForm = Ui.form("Warehouse", warehouse, "Section", section, "Location", location,
            "Item", stockItem, "Quantity", stockQty);
        JPanel stockSide = new JPanel(new BorderLayout());
        stockSide.add(stockForm, BorderLayout.NORTH);
        stockSide.add(Ui.buttons(
            button("Add stock", Permission.MANAGE_INVENTORY, this::addStock),
            button("Set quantity of selected", Permission.MANAGE_INVENTORY, this::adjust)), BorderLayout.SOUTH);
        JSplitPane stockViews = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            Ui.titled("Warehouse structure", new JScrollPane(tree)),
            Ui.titled("Stock levels", new JScrollPane(stockTable)));
        stockViews.setResizeWeight(0.4);
        JPanel stockBox = new JPanel(new BorderLayout(6, 6));
        stockBox.add(stockViews, BorderLayout.CENTER);
        stockBox.add(stockSide, BorderLayout.EAST);

        JTabbedPane inner = new JTabbedPane();
        inner.addTab("Stock & warehouses", stockBox);
        inner.addTab("Donated supplies", donationBox);
        add(inner, BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        load(() -> {
            donations.setRowCount(0);
            for (Donation d : ops.listDonations()) {
                donations.addRow(new Object[]{d.getId(), d.getDonorName(), d.getItemName(), d.getQuantity(),
                    d.getExpirationDate().isEmpty() ? "-" : d.getExpirationDate(),
                    d.getReceivedAt().toLocalDate(), d.getStatus()});
            }
            stock.setRowCount(0);
            for (StockItem s : ops.listStock()) {
                stock.addRow(new Object[]{s.id, s.name, s.quantity, s.location});
            }
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("All warehouses");
            for (Warehouse w : ops.listWarehouses()) {
                root.add(node(w));
            }
            tree.setModel(new DefaultTreeModel(root));
            for (int i = 0; i < tree.getRowCount(); i++) tree.expandRow(i);
        });
    }

    private DefaultMutableTreeNode node(InventoryComponent component) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(
            component.getName() + "  (" + component.getTotalQuantity() + ")");
        for (InventoryComponent child : component.getChildren()) {
            node.add(node(child));
        }
        return node;
    }

    private void recordDonation() throws Exception {
        ops.recordDonation(donor.getText(), item.getText(), Ui.number(quantity, "Quantity"), expires.getText());
        donor.setText("");
        item.setText("");
        quantity.setText("");
        expires.setText("");
    }

    private void verify() throws Exception {
        ops.verifyDonation((Long) Ui.selected(donationTable, "donation"));
    }

    private void reject() throws Exception {
        ops.rejectDonation((Long) Ui.selected(donationTable, "donation"));
    }

    private void addStock() {
        ops.addStockItem(warehouse.getText(), section.getText(), location.getText(), stockItem.getText(),
            Ui.number(stockQty, "Quantity"));
        stockItem.setText("");
        stockQty.setText("");
    }

    private void adjust() {
        long id = (Long) Ui.selected(stockTable, "stock item");
        int value = Integer.parseInt(Ui.ask(this, "New quantity:"));
        ops.adjustStock(id, value);
    }
}
