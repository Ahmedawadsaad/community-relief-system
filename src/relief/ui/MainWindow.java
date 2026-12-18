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
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainWindow {

    private final ReliefSystem system;
    private final JFrame frame = new JFrame("Community Relief Inventory & Volunteer Coordination (prototype)");
    private final List<ReliefPanel> panels = new ArrayList<>();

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
        List<UserAccount> accounts = system.people.listAccounts();
        JComboBox<UserAccount> choice = new JComboBox<>(accounts.toArray(new UserAccount[0]));
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JLabel("<html><b>Sign in as</b> (fictional demo accounts, no passwords):</html>"), BorderLayout.NORTH);
        panel.add(choice, BorderLayout.CENTER);
        panel.add(new JLabel("<html><i>Training prototype with fictional data.<br>"
            + "Not a live emergency-response service.</i></html>"), BorderLayout.SOUTH);
        int answer = JOptionPane.showConfirmDialog(frame.isVisible() ? frame : null, panel, "Community Relief - sign in",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return answer == JOptionPane.OK_OPTION ? (UserAccount) choice.getSelectedItem() : null;
    }

    private void show(UserAccount account) {
        Volunteer profile = account.getRole() == Role.VOLUNTEER
            ? system.people.findVolunteer(account.getVolunteerId()) : null;
        UserSession session = new UserSession(account, profile);
        SecuredOperations ops = new SecuredOperations(new ReliefCoordinator(system), session, system.audit);

        panels.clear();
        JTabbedPane tabs = new JTabbedPane();
        addTab(tabs, "Partners & Volunteers", new PeoplePanel(ops, session), session.can(Permission.MANAGE_PEOPLE));
        addTab(tabs, "Inventory & Donations", new InventoryPanel(ops, session),
            session.can(Permission.MANAGE_INVENTORY) || session.can(Permission.RECORD_DONATION));
        addTab(tabs, "Aid Kits", new KitsPanel(ops, session), session.can(Permission.MANAGE_INVENTORY));
        addTab(tabs, "Assistance Requests", new RequestsPanel(ops, session),
            session.can(Permission.SUBMIT_REQUEST) || session.can(Permission.REVIEW_REQUEST)
                || account.getRole() == Role.PARTNER_REP);
        addTab(tabs, "Allocation", new AllocationPanel(ops, session), session.can(Permission.ALLOCATE_STOCK));
        addTab(tabs, "Dispatch & Delivery", new DispatchPanel(ops, session),
            session.can(Permission.ASSIGN_DISPATCH) || session.can(Permission.UPDATE_DELIVERY));
        addTab(tabs, "Notifications & Reports", new ReportsPanel(ops, session), true);
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected instanceof ReliefPanel) ((ReliefPanel) selected).refresh();
        });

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
        switchUser.addActionListener(e -> {
            UserAccount next = askForAccount();
            if (next != null) show(next);
        });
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

    private void addTab(JTabbedPane tabs, String title, ReliefPanel panel, boolean visible) {
        if (visible) {
            tabs.addTab(title, panel);
            panels.add(panel);
        }
    }

    JFrame getFrame() {
        return frame;
    }

    List<ReliefPanel> getPanels() {
        return panels;
    }
}
