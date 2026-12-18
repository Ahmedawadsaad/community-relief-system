package relief.ui;

import relief.app.ReliefOperations;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.*;
import java.awt.*;

abstract class ReliefPanel extends JPanel {

    protected final ReliefOperations ops;
    protected final UserSession session;

    ReliefPanel(ReliefOperations ops, UserSession session) {
        super(new BorderLayout(8, 8));
        this.ops = ops;
        this.session = session;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    abstract void refresh();

    protected JButton button(String text, Permission needed, Ui.Action action) {
        JButton button = new JButton(text);
        if (needed != null && !session.can(needed)) {
            button.setEnabled(false);
            button.setToolTipText("Your role cannot do this.");
        }
        button.addActionListener(e -> {
            if (Ui.run(this, action)) {
                refresh();
            }
        });
        return button;
    }

    protected void load(Ui.Action action) {
        Ui.run(this, action);
    }
}
