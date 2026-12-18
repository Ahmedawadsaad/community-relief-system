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

public class InventoryPanel extends ReliefPanel {
    private DefaultTableModel donations = Ui.model("ID", "Donor", "Item", "Qty", "Expires", "Received", "Status");
    private DefaultTableModel stock = Ui.model("ID", "Item", "Quantity", "Location");
    private JTable donationTable = Ui.table(donations);
    private JTable stockTable = Ui.table(stock);
    private JTree tree = new JTree(new DefaultMutableTreeNode("Inventory"));

    private JTextField donor = new JTextField(14);
    private JTextField item = new JTextField(14);
    private JTextField quantity = new JTextField(5);
    private JTextField expires = new JTextField(10);

    private JTextField warehouse = new JTextField("Main Warehouse", 12);
    private JTextField section = new JTextField(10);
    private JTextField location = new JTextField(10);
    private JTextField stockItem = new JTextField(12);
    private JTextField stockQty = new JTextField(5);

    public InventoryPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);

        expires.setToolTipText("yyyy-mm-dd, leave empty if it does not expire");
        JPanel donationForm = Ui.form("Donor", donor, "Item", item, "Quantity", quantity, "Expires (yyyy-mm-dd)", expires);
        JPanel donationSide = new JPanel(new BorderLayout());
        donationSide.add(donationForm, BorderLayout.NORTH);
        donationSide.add(Ui.buttons(
            button("Record delivery", Permission.RECORD_DONATION),
            button("Verify into stock", Permission.MANAGE_INVENTORY),
            button("Reject", Permission.MANAGE_INVENTORY)), BorderLayout.SOUTH);
        JPanel donationBox = new JPanel(new BorderLayout(6, 6));
        donationBox.add(new JScrollPane(donationTable), BorderLayout.CENTER);
        donationBox.add(donationSide, BorderLayout.EAST);

        JPanel stockForm = Ui.form("Warehouse", warehouse, "Section", section, "Location", location,
            "Item", stockItem, "Quantity", stockQty);
        JPanel stockSide = new JPanel(new BorderLayout());
        stockSide.add(stockForm, BorderLayout.NORTH);
        stockSide.add(Ui.buttons(
            button("Add stock", Permission.MANAGE_INVENTORY),
            button("Set quantity of selected", Permission.MANAGE_INVENTORY)), BorderLayout.SOUTH);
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
    protected void loadData() throws Exception {
        donations.setRowCount(0);
        for (Donation donation : ops.listDonations()) {
            String expiration = donation.getExpirationDate();
            if (expiration.isEmpty()) {
                expiration = "-";
            }
            donations.addRow(new Object[]{donation.getId(), donation.getDonorName(), donation.getItemName(),
                donation.getQuantity(), expiration, donation.getReceivedAt().toLocalDate(), donation.getStatus()});
        }
        stock.setRowCount(0);
        for (StockItem item : ops.listStock()) {
            stock.addRow(new Object[]{item.getId(), item.getName(), item.getQuantity(), item.getLocation()});
        }
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("All warehouses");
        for (Warehouse warehouse : ops.listWarehouses()) {
            root.add(node(warehouse));
        }
        tree.setModel(new DefaultTreeModel(root));
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
    }

    @Override
    protected void buttonClicked(String name) throws Exception {
        if (name.equals("Record delivery")) {
            recordDonation();
        } else if (name.equals("Verify into stock")) {
            verify();
        } else if (name.equals("Reject")) {
            reject();
        } else if (name.equals("Add stock")) {
            addStock();
        } else if (name.equals("Set quantity of selected")) {
            adjust();
        }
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
