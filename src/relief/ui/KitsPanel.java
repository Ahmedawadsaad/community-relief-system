package relief.ui;

import relief.ReliefRequest;
import relief.StockItem;
import relief.app.ReliefOperations;
import relief.kits.KitComponent;
import relief.kits.KitDefinition;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

class KitsPanel extends ReliefPanel {

    private final DefaultTableModel kits = Ui.model("Kit", "Type", "Contents", "Kits in stock", "Can still build");
    private final JTable kitTable = Ui.table(kits);
    private final JTextField name = new JTextField(16);
    private final JComboBox<ReliefRequest.Type> type = new JComboBox<>(ReliefRequest.Type.values());
    private final JTextArea components = new JTextArea(6, 22);
    private final JTextField count = new JTextField("1", 4);

    KitsPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);
        components.setText("Rice (1kg), 2\nCanned Beans, 1");
        components.setToolTipText("One component per line: item name, quantity");

        JPanel form = Ui.form("Kit name", name, "Type", type, "Contents (item, qty)", new JScrollPane(components));
        JPanel side = new JPanel(new BorderLayout());
        side.add(Ui.titled("Define a reusable kit", form), BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(0, 1, 4, 4));
        actions.add(button("Save kit definition", Permission.MANAGE_INVENTORY, this::define));
        actions.add(button("Duplicate selected as variant", Permission.MANAGE_INVENTORY, this::duplicate));
        JPanel assemble = new JPanel(new FlowLayout(FlowLayout.LEFT));
        assemble.add(new JLabel("Assemble"));
        assemble.add(count);
        assemble.add(button("kits of selected", Permission.MANAGE_INVENTORY, this::assemble));
        actions.add(assemble);
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(Ui.titled("Actions", actions), BorderLayout.NORTH);
        side.add(holder, BorderLayout.CENTER);

        add(new JScrollPane(kitTable), BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        add(new JLabel("Assembling kits takes the components out of stock and adds ready kits under "
            + "Main Warehouse / Aid Kits. A kit can only be built if every component is in stock."), BorderLayout.SOUTH);
    }

    @Override
    void refresh() {
        load(() -> {
            List<StockItem> stock = ops.listStock();
            kits.setRowCount(0);
            for (KitDefinition k : ops.listKits()) {
                kits.addRow(new Object[]{k.getName(), k.getType(), k.getComponents(),
                    quantityOf(stock, k.getName()), buildable(stock, k)});
            }
        });
    }

    private int quantityOf(List<StockItem> stock, String itemName) {
        int total = 0;
        for (StockItem s : stock) if (s.name.equals(itemName)) total += s.quantity;
        return total;
    }

    private int buildable(List<StockItem> stock, KitDefinition kit) {
        int max = Integer.MAX_VALUE;
        for (KitComponent c : kit.getComponents()) {
            max = Math.min(max, quantityOf(stock, c.getItemName()) / c.getQuantity());
        }
        return max;
    }

    private void define() {
        List<KitComponent> list = new ArrayList<>();
        for (String line : components.getText().split("\\r?\\n")) {
            if (line.trim().isEmpty()) continue;
            int comma = line.lastIndexOf(',');
            if (comma < 0) throw new IllegalArgumentException("Write each component as: item name, quantity");
            list.add(new KitComponent(line.substring(0, comma), Integer.parseInt(line.substring(comma + 1).trim())));
        }
        ops.defineKit(new KitDefinition(name.getText(), (ReliefRequest.Type) type.getSelectedItem(), list));
        name.setText("");
    }

    private void duplicate() {
        String source = (String) Ui.selected(kitTable, "kit");
        ops.duplicateKit(source, Ui.ask(this, "Name of the new variant of " + source + ":"));
    }

    private void assemble() {
        String kit = (String) Ui.selected(kitTable, "kit");
        ops.assembleKits(kit, Ui.number(count, "Number of kits"));
    }
}
