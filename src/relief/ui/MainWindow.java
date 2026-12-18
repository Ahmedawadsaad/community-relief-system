package relief.ui;

import relief.app.ReliefCoordinator;
import relief.app.ReliefSystem;
import relief.app.SecuredOperations;
import relief.dispatch.Volunteer;
import relief.people.Permission;
import relief.people.Role;
import relief.people.UserAccount;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class MainWindow implements ActionListener, ChangeListener {
    private ReliefSystem system;
    private JFrame frame = new JFrame("Community Relief Inventory & Volunteer Coordination (prototype)");
    private JTabbedPane tabs = new JTabbedPane();

    public MainWindow(ReliefSystem system) {
        this.system = system;
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1280, 760);
        frame.setLocationRelativeTo(null);
    }

    public void start() {
        UserAccount account = askForAccount();
        if (account == null) {
            System.exit(0);
        }
        show(account);
    }

    private UserAccount askForAccount() {
        List<UserAccount> accounts = system.getPeople().listAccounts();
        JComboBox<UserAccount> choice = new JComboBox<>(accounts.toArray(new UserAccount[0]));
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JLabel("<html><b>Sign in as</b> (fictional demo accounts, no passwords):</html>"), BorderLayout.NORTH);
        panel.add(choice, BorderLayout.CENTER);
        panel.add(new JLabel("<html><i>Training prototype with fictional data.<br>"
            + "Not a live emergency-response service.</i></html>"), BorderLayout.SOUTH);
        Component parent = null;
        if (frame.isVisible()) {
            parent = frame;
        }
        int answer = JOptionPane.showConfirmDialog(parent, panel, "Community Relief - sign in",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer == JOptionPane.OK_OPTION) {
            return (UserAccount) choice.getSelectedItem();
        }
        return null;
    }

    private void show(UserAccount account) {
        Volunteer profile = null;
        if (account.getRole() == Role.VOLUNTEER) {
            profile = system.getPeople().findVolunteer(account.getVolunteerId());
        }
        UserSession session = new UserSession(account, profile);
        SecuredOperations ops = new SecuredOperations(new ReliefCoordinator(system), session, system.getAudit());

        tabs = new JTabbedPane();
        addTab("Partners & Volunteers", new PeoplePanel(ops, session), session.can(Permission.MANAGE_PEOPLE));
        addTab("Inventory & Donations", new InventoryPanel(ops, session),
            session.can(Permission.MANAGE_INVENTORY) || session.can(Permission.RECORD_DONATION));
        addTab("Aid Kits", new KitsPanel(ops, session), session.can(Permission.MANAGE_INVENTORY));
        addTab("Assistance Requests", new RequestsPanel(ops, session),
            session.can(Permission.SUBMIT_REQUEST) || session.can(Permission.REVIEW_REQUEST)
                || account.getRole() == Role.PARTNER_REP);
        addTab("Allocation", new AllocationPanel(ops, session), session.can(Permission.ALLOCATE_STOCK));
        addTab("Dispatch & Delivery", new DispatchPanel(ops, session),
            session.can(Permission.ASSIGN_DISPATCH) || session.can(Permission.UPDATE_DELIVERY));
        addTab("Notifications & Reports", new ReportsPanel(ops, session), true);
        tabs.addChangeListener(this);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        header.setBackground(new Color(0x23, 0x4E, 0x70));
        JLabel who = new JLabel("Signed in: " + account.getDisplayName() + "  |  Role: " + account.getRole().label()
            + "  |  Permissions: " + session.permissions().size());
        who.setForeground(Color.WHITE);
        who.setFont(who.getFont().deriveFont(Font.BOLD, 13f));
        JLabel notice = new JLabel("PROTOTYPE - fictional data only - not a live emergency-response service   ");
        notice.setForeground(new Color(0xFF, 0xD5, 0x80));
        JButton switchUser = new JButton("Switch user");
        switchUser.addActionListener(this);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(notice);
        right.add(switchUser);
        header.add(who, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        frame.getContentPane().removeAll();
        frame.add(header, BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);
        frame.revalidate();
        frame.repaint();
        if (tabs.getTabCount() > 0) {
            ((ReliefPanel) tabs.getComponentAt(0)).refresh();
        }
        frame.setVisible(true);
    }

    private void addTab(String title, ReliefPanel panel, boolean visible) {
        if (visible) {
            tabs.addTab(title, panel);
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        UserAccount next = askForAccount();
        if (next != null) {
            show(next);
        }
    }

    @Override
    public void stateChanged(ChangeEvent event) {
        ReliefPanel selected = (ReliefPanel) tabs.getSelectedComponent();
        selected.refresh();
    }
}
