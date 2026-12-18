package relief.notify;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Swing tab that shows partner notifications and the operational reports.
 * It is part of the Notifications, Exceptions & Reporting module (Member 6).
 */
public class NotificationsReportsPanel extends JPanel {

    private final ReportService reports;

    private final JTextArea reportArea = new JTextArea(22, 60);

    public NotificationsReportsPanel(ReportService reports) {
        this.reports = reports;

        setLayout(new BorderLayout(8, 8));

        JPanel buttons = new JPanel();
        JButton refresh = new JButton("Run Reports");
        JButton notify = new JButton("Show Partner Notifications");
        buttons.add(refresh);
        buttons.add(notify);
        add(buttons, BorderLayout.NORTH);

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(reportArea), BorderLayout.CENTER);

        refresh.addActionListener(e -> showReports());
        notify.addActionListener(e -> showNotifications());

        showReports();
    }

    private void showReports() {
        try {
            reportArea.setText(reports.fullReport());
            reportArea.setCaretPosition(0);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Reports", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showNotifications() {
        reportArea.setText(reports.notificationsReport());
        reportArea.setCaretPosition(0);
    }
}
