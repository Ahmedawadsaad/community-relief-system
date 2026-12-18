package relief.ui;

import relief.app.ReliefOperations;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public abstract class ReliefPanel extends JPanel implements ActionListener {
    protected ReliefOperations ops;
    protected UserSession session;

    public ReliefPanel(ReliefOperations ops, UserSession session) {
        super(new BorderLayout(8, 8));
        this.ops = ops;
        this.session = session;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    protected abstract void loadData() throws Exception;

    protected abstract void buttonClicked(String name) throws Exception;

    public void refresh() {
        try {
            loadData();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            buttonClicked(event.getActionCommand());
            refresh();
        } catch (Exception e) {
            Ui.showError(this, e);
        }
    }

    protected JButton button(String text, Permission needed) {
        JButton button = new JButton(text);
        if (needed != null && !session.can(needed)) {
            button.setEnabled(false);
            button.setToolTipText("Your role cannot do this.");
        }
        button.addActionListener(this);
        return button;
    }
}
