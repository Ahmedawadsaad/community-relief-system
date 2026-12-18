package relief.ui;

import relief.app.ReliefOperations;
import relief.dispatch.Skill;
import relief.dispatch.Volunteer;
import relief.people.DutyRole;
import relief.people.PartnerOrganization;
import relief.people.Permission;
import relief.people.Role;
import relief.people.UserAccount;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class PeoplePanel extends ReliefPanel {
    private DefaultTableModel partners = Ui.model("ID", "Partner", "Contact", "Record format", "Active");
    private DefaultTableModel volunteers = Ui.model("ID", "Name", "Skills", "Duties", "Availability", "Free now");
    private DefaultTableModel accounts = Ui.model("ID", "Username", "Name", "Role", "Linked to");
    private JTable partnerTable = Ui.table(partners);
    private JTable volunteerTable = Ui.table(volunteers);

    private JTextField partnerName = new JTextField(16);
    private JTextField partnerContact = new JTextField(16);
    private JComboBox<PartnerOrganization.RecordFormat> partnerFormat =
        new JComboBox<>(PartnerOrganization.RecordFormat.values());

    private JTextField volunteerName = new JTextField(16);
    private JTextField volunteerAvailability = new JTextField(16);
    private Map<Skill, JCheckBox> skillBoxes = new LinkedHashMap<>();
    private Map<DutyRole, JCheckBox> dutyBoxes = new LinkedHashMap<>();

    private JTextField username = new JTextField(12);
    private JTextField displayName = new JTextField(16);
    private JComboBox<Role> role = new JComboBox<>(Role.values());
    private JComboBox<Object> linkedTo = new JComboBox<>();

    public PeoplePanel(ReliefOperations ops, UserSession session) {
        super(ops, session);

        JPanel partnerForm = Ui.form("Name", partnerName, "Contact", partnerContact, "Sends records as", partnerFormat);
        JPanel partnerSide = new JPanel(new BorderLayout());
        partnerSide.add(partnerForm, BorderLayout.NORTH);
        partnerSide.add(Ui.buttons(
            button("Add partner", Permission.MANAGE_PEOPLE),
            button("Activate / deactivate", Permission.MANAGE_PEOPLE)), BorderLayout.SOUTH);
        JPanel partnerBox = new JPanel(new BorderLayout(6, 6));
        partnerBox.add(new JScrollPane(partnerTable), BorderLayout.CENTER);
        partnerBox.add(partnerSide, BorderLayout.EAST);

        JPanel skills = new JPanel(new GridLayout(0, 2));
        for (Skill skill : Skill.values()) {
            JCheckBox box = new JCheckBox(skill.name());
            skillBoxes.put(skill, box);
            skills.add(box);
        }
        JPanel duties = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        for (DutyRole duty : DutyRole.values()) {
            JCheckBox box = new JCheckBox(duty.name());
            dutyBoxes.put(duty, box);
            duties.add(box);
        }
        JPanel volunteerForm = Ui.form("Name", volunteerName, "Availability", volunteerAvailability,
            "Skills", skills, "Duties", duties);
        JPanel volunteerSide = new JPanel(new BorderLayout());
        volunteerSide.add(volunteerForm, BorderLayout.NORTH);
        volunteerSide.add(Ui.buttons(
            button("Register", Permission.MANAGE_PEOPLE),
            button("Set duties of selected", Permission.MANAGE_PEOPLE),
            button("Toggle free / busy", Permission.MANAGE_PEOPLE)), BorderLayout.SOUTH);
        JPanel volunteerBox = new JPanel(new BorderLayout(6, 6));
        volunteerBox.add(new JScrollPane(volunteerTable), BorderLayout.CENTER);
        volunteerBox.add(volunteerSide, BorderLayout.EAST);

        role.addActionListener(this);
        JPanel accountForm = Ui.form("Username", username, "Display name", displayName, "Role", role,
            "Partner / volunteer", linkedTo);
        JPanel accountSide = new JPanel(new BorderLayout());
        accountSide.add(accountForm, BorderLayout.NORTH);
        accountSide.add(Ui.buttons(button("Create account", Permission.MANAGE_PEOPLE)), BorderLayout.SOUTH);
        JPanel accountBox = new JPanel(new BorderLayout(6, 6));
        accountBox.add(new JScrollPane(Ui.table(accounts)), BorderLayout.CENTER);
        accountBox.add(accountSide, BorderLayout.EAST);

        JTabbedPane inner = new JTabbedPane();
        inner.addTab("Partner organizations", partnerBox);
        inner.addTab("Volunteers & duties", volunteerBox);
        inner.addTab("Accounts & roles", accountBox);
        add(inner, BorderLayout.CENTER);
    }

    @Override
    protected void loadData() throws Exception {
        partners.setRowCount(0);
        for (PartnerOrganization partner : ops.listPartners()) {
            partners.addRow(new Object[]{partner.getId(), partner.getName(), partner.getContact(),
                partner.getFormat(), Ui.yesOrNo(partner.isActive())});
        }
        volunteers.setRowCount(0);
        for (Volunteer volunteer : ops.listVolunteers()) {
            String free = "On a delivery";
            if (volunteer.isAvailable()) {
                free = "Yes";
            }
            volunteers.addRow(new Object[]{volunteer.getId(), volunteer.getName(), volunteer.getSkills(),
                volunteer.getDuties(), volunteer.getAvailability(), free});
        }
        accounts.setRowCount(0);
        if (session.can(Permission.MANAGE_PEOPLE)) {
            for (UserAccount account : ops.listAccounts()) {
                String link = "-";
                if (account.getPartnerId() != null) {
                    link = "Partner #" + account.getPartnerId();
                } else if (account.getVolunteerId() != null) {
                    link = "Volunteer " + account.getVolunteerId();
                }
                accounts.addRow(new Object[]{account.getId(), account.getUsername(), account.getDisplayName(),
                    account.getRole(), link});
            }
        }
        fillLinkOptions();
    }

    @Override
    protected void buttonClicked(String name) throws Exception {
        if (name.equals("Add partner")) {
            addPartner();
        } else if (name.equals("Activate / deactivate")) {
            togglePartner();
        } else if (name.equals("Register")) {
            registerVolunteer();
        } else if (name.equals("Set duties of selected")) {
            updateDuties();
        } else if (name.equals("Toggle free / busy")) {
            toggleVolunteer();
        } else if (name.equals("Create account")) {
            addAccount();
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == role) {
            fillLinkOptions();
        } else {
            super.actionPerformed(event);
        }
    }

    private void fillLinkOptions() {
        linkedTo.removeAllItems();
        Role selected = (Role) role.getSelectedItem();
        if (selected == Role.PARTNER_REP) {
            for (PartnerOrganization partner : ops.listPartners()) {
                linkedTo.addItem(partner);
            }
        } else if (selected == Role.VOLUNTEER) {
            for (Volunteer volunteer : ops.listVolunteers()) {
                linkedTo.addItem(volunteer);
            }
        } else {
            linkedTo.addItem("(none)");
        }
    }

    private void addPartner() {
        ops.addPartner(partnerName.getText(), partnerContact.getText(),
            (PartnerOrganization.RecordFormat) partnerFormat.getSelectedItem());
        partnerName.setText("");
        partnerContact.setText("");
    }

    private void togglePartner() {
        long id = (Long) Ui.selected(partnerTable, "partner");
        for (PartnerOrganization partner : ops.listPartners()) {
            if (partner.getId() == id) {
                ops.setPartnerActive(id, !partner.isActive());
            }
        }
    }

    private void registerVolunteer() {
        ops.registerVolunteer(volunteerName.getText(), checkedSkills(), checkedDuties(), volunteerAvailability.getText());
        volunteerName.setText("");
        volunteerAvailability.setText("");
    }

    private void updateDuties() {
        String id = (String) Ui.selected(volunteerTable, "volunteer");
        String availability = volunteerAvailability.getText().trim();
        if (availability.isEmpty()) {
            for (Volunteer volunteer : ops.listVolunteers()) {
                if (volunteer.getId().equals(id)) {
                    availability = volunteer.getAvailability();
                }
            }
        }
        ops.updateVolunteer(id, checkedDuties(), availability);
    }

    private void toggleVolunteer() {
        String id = (String) Ui.selected(volunteerTable, "volunteer");
        for (Volunteer volunteer : ops.listVolunteers()) {
            if (volunteer.getId().equals(id)) {
                ops.setVolunteerAvailable(id, !volunteer.isAvailable());
            }
        }
    }

    private void addAccount() {
        Role selected = (Role) role.getSelectedItem();
        Object link = linkedTo.getSelectedItem();
        Long partnerId = null;
        String volunteerId = null;
        if (selected == Role.PARTNER_REP && link != null) {
            partnerId = ((PartnerOrganization) link).getId();
        } else if (selected == Role.VOLUNTEER && link != null) {
            volunteerId = ((Volunteer) link).getId();
        }
        ops.addAccount(username.getText(), displayName.getText(), selected, partnerId, volunteerId);
        username.setText("");
        displayName.setText("");
    }

    private Set<Skill> checkedSkills() {
        Set<Skill> set = EnumSet.noneOf(Skill.class);
        for (Skill skill : Skill.values()) {
            if (skillBoxes.get(skill).isSelected()) {
                set.add(skill);
            }
        }
        return set;
    }

    private Set<DutyRole> checkedDuties() {
        Set<DutyRole> set = EnumSet.noneOf(DutyRole.class);
        for (DutyRole duty : DutyRole.values()) {
            if (dutyBoxes.get(duty).isSelected()) {
                set.add(duty);
            }
        }
        return set;
    }
}
