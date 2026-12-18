package relief.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

final class Ui {

    interface Action {
        void run() throws Exception;
    }

    private Ui() {
    }

    static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    static boolean run(Component parent, Action action) {
        try {
            action.run();
            return true;
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.toString() : e.getMessage();
            String title = e instanceof SecurityException ? "Not allowed" : "Could not complete";
            JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    static Object selected(JTable table, String what) {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a " + what + " first.");
        return table.getValueAt(row, 0);
    }

    static String ask(Component parent, String question) {
        String answer = JOptionPane.showInputDialog(parent, question);
        if (answer == null) throw new IllegalArgumentException("Cancelled.");
        return answer.trim();
    }

    static int number(JTextField field, String name) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number.");
        }
    }

    static JPanel titled(String title, Component content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(title), BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    static JPanel form(Object... labelsAndFields) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            form.add(new JLabel(labelsAndFields[i].toString()), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            form.add((Component) labelsAndFields[i + 1], c);
        }
        return form;
    }

    static JPanel buttons(JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (JButton b : buttons) row.add(b);
        return row;
    }

    static JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }
}
