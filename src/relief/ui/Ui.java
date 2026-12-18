package relief.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

class Ui {
    static DefaultTableModel model(String... columns) {
        return new ReadOnlyTableModel(columns);
    }

    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    static void showError(Component parent, Exception error) {
        String title = "Could not complete";
        if (error instanceof SecurityException) {
            title = "Not allowed";
        }
        String message = error.getMessage();
        if (message == null) {
            message = error.toString();
        }
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    static String yesOrNo(boolean value) {
        if (value) {
            return "Yes";
        }
        return "No";
    }

    static Object selected(JTable table, String what) {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Select a " + what + " first.");
        }
        return table.getValueAt(row, 0);
    }

    static String ask(Component parent, String question) {
        String answer = JOptionPane.showInputDialog(parent, question);
        if (answer == null) {
            throw new IllegalArgumentException("Cancelled.");
        }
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
        GridBagConstraints position = new GridBagConstraints();
        position.insets = new Insets(3, 4, 3, 4);
        position.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            position.gridy = i / 2;
            position.gridx = 0;
            position.weightx = 0;
            position.fill = GridBagConstraints.NONE;
            form.add(new JLabel(labelsAndFields[i].toString()), position);
            position.gridx = 1;
            position.weightx = 1;
            position.fill = GridBagConstraints.HORIZONTAL;
            form.add((Component) labelsAndFields[i + 1], position);
        }
        return form;
    }

    static JPanel buttons(JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (JButton button : buttons) {
            row.add(button);
        }
        return row;
    }

    static JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }
}
