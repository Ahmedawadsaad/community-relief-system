package relief.ui;

import relief.app.ReliefOperations;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.*;
import java.awt.*;

class ReportsPanel extends ReliefPanel {

    private final JTextArea notifications = Ui.textArea();
    private final JTextArea report = Ui.textArea();

    ReportsPanel(ReliefOperations ops, UserSession session) {
        super(ops, session);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            Ui.titled("Notifications & alerts", new JScrollPane(notifications)),
            Ui.titled("Reports: request status, pending needs, deliveries, expiring donations, inventory",
                new JScrollPane(report)));
        split.setResizeWeight(0.45);
        add(Ui.buttons(button("Refresh", Permission.VIEW_REPORTS, () -> { })), BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    @Override
    void refresh() {
        load(() -> {
            notifications.setText(ops.notifications());
            notifications.setCaretPosition(0);
            report.setText(ops.operationsReport());
            report.setCaretPosition(0);
        });
    }
}
