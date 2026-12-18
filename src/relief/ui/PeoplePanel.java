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
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

class PeoplePanel extends ReliefPanel {

    private final DefaultTableModel partners = Ui.model("ID", "Partner", "Contact", "Record format", "Active");
    private final DefaultTableModel volunteers = Ui.model("ID", "Name", "Skills", "Duties", "Availability", "Free now");
    private final DefaultTableModel accounts = Ui.model("ID", "Username", "Name", "Role", "Linked to");
    private final JTable partnerTable = Ui.table(partners);
    private final JTable volunteerTable = Ui.table(volunteers);

    private final JTextField partnerName = new JTextField(16);
    private final JTextField partnerContact = new JTextField(16);
    private final JComboBox<PartnerOrganization.RecordFormat> partnerFormat =
        new JComboBox<>(PartnerOrganization.RecordFormat.values());

    private final JTextField volunteerName = new JTextField(16);
    private final JTextField volunteerAvailability = new JTextField(16);
    private final Map<Skill, JCheckBox> skillBoxes = new LinkedHashMap<>();
    private final Map<DutyRole, JCheckBox> dutyBoxes = new LinkedHashMap<>();

    private final JTextField username = new JTextField(12);
    private final JTextField displayName = new JTextField(16);
    private final JComboBox<Role> role = new JComboBox<>(Role.values());
    private final JComboBox<Object> linkedTo = new JComboBox<>();

    PeoplePanel(ReliefOperations ops, UserSession session) {
        super(ops, session);

        JPanel partnerForm = Ui.form("Name", partnerName, "Contact", partnerContact, "Sends records as", partnerFormat);
        JPanel partnerSide = new JPanel(new BorderLayout());
        partnerSide.add(partnerForm, BorderLayout.NORTH);
        partnerSide.add(Ui.buttons(
            button("Add partner", Permission.MANAGE_PEOPLE, this::addPartner),
            button("Activate / deactivate", Permission.MANAGE_PEOPLE, this::togglePartner)), BorderLayout.SOUTH);
        JPanel partnerBox = new JPanel(new BorderLayout(6, 6));
        partnerBox.add(new JScrollPane(partnerTable), BorderLayout.CENTER);
        partnerBox.add(partnerSide, BorderLayout.EAST);

        JPanel skills = new JPanel(new GridLayout(0, 2));
        for (Skill s : Skill.values()) {
            JCheckBox box = new JCheckBox(s.name());
            skillBoxes.put(s, box);
            skills.add(box);
        }
        JPanel duties = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        for (DutyRole d : DutyRole.values()) {
            JCheckBox box = new JCheckBox(d.name());
            dutyBoxes.put(d, box);
            duties.add(box);
        }
        JPanel volunteerForm = Ui.form("Name", volunteerName, "Availability", volunteerAvailability,
            "Skills", skills, "Duties", duties);
        JPanel volunteerSide = new JPanel(new BorderLayout());
        volunteerSide.add(volunteerForm, BorderLayout.NORTH);
        volunteerSide.add(Ui.buttons(
            button("Register", Permission.MANAGE_PEOPLE, this::registerVolunteer),
            button("Set duties of selected", Permission.MANAGE_PEOPLE, this::updateDuties),
            button("Toggle free / busy", Permission.MANAGE_PEOPLE, this::toggleVolunteer)), BorderLayout.SOUTH);
        JPanel volunteerBox = new JPanel(new BorderLayout(6, 6));
        volunteerBox.add(new JScrollPane(volunteerTable), BorderLayout.CENTER);
        volunteerBox.add(volunteerSide, BorderLayout.EAST);

        role.addActionListener(e -> fillLinkOptions());
        JPanel accountForm = Ui.form("Username", username, "Display name", displayName, "Role", role,
            "Partner / volunteer", linkedTo);
        JPanel accountSide = new JPanel(new BorderLayout());
        accountSide.add(accountForm, BorderLayout.NORTH);
        accountSide.add(Ui.buttons(button("Create account", Permission.MANAGE_PEOPLE, this::addAccount)), BorderLayout.SOUTH);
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
    void refresh() {
        load(() -> {
            partners.setRowCount(0);
            for (PartnerOrganization p : ops.listPartners()) {
                partners.addRow(new Object[]{p.getId(), p.getName(), p.getContact(), p.getFormat(), p.isActive() ? "Yes" : "No"});
            }
            volunteers.setRowCount(0);
            for (Volunteer v : ops.listVolunteers()) {
                volunteers.addRow(new Object[]{v.getId(), v.getName(), v.getSkills(), v.getDuties(),
                    v.getAvailability(), v.isAvailable() ? "Yes" : "On a delivery"});
            }
            accounts.setRowCount(0);
            if (session.can(Permission.MANAGE_PEOPLE)) {
                for (UserAccount a : ops.listAccounts()) {
                    String link = a.getPartnerId() != null ? "Partner #" + a.getPartnerId()
                        : a.getVolunteerId() != null ? "Volunteer " + a.getVolunteerId() : "-";
                    accounts.addRow(new Object[]{a.getId(), a.getUsername(), a.getDisplayName(), a.getRole(), link});
                }
            }
            fillLinkOptions();
        });
    }

    private void fillLinkOptions() {
        linkedTo.removeAllItems();
        Role selected = (Role) role.getSelectedItem();
        if (selected == Role.PARTNER_REP) {
            for (PartnerOrganization p : ops.listPartners()) linkedTo.addItem(p);
        } else if (selected == Role.VOLUNTEER) {
            for (Volunteer v : ops.listVolunteers()) linkedTo.addItem(v);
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
        for (PartnerOrganization p : ops.listPartners()) {
            if (p.getId() == id) ops.setPartnerActive(id, !p.isActive());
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
            for (Volunteer v : ops.listVolunteers()) if (v.getId().equals(id)) availability = v.getAvailability();
        }
        ops.updateVolunteer(id, checkedDuties(), availability);
    }

    private void toggleVolunteer() {
        String id = (String) Ui.selected(volunteerTable, "volunteer");
        for (Volunteer v : ops.listVolunteers()) {
            if (v.getId().equals(id)) ops.setVolunteerAvailable(id, !v.isAvailable());
        }
    }

    private void addAccount() {
        Role r = (Role) role.getSelectedItem();
        Object link = linkedTo.getSelectedItem();
        Long partnerId = link instanceof PartnerOrganization ? ((PartnerOrganization) link).getId() : null;
        String volunteerId = link instanceof Volunteer ? ((Volunteer) link).getId() : null;
        ops.addAccount(username.getText(), displayName.getText(), r, partnerId, volunteerId);
        username.setText("");
        displayName.setText("");
    }

    private Set<Skill> checkedSkills() {
        Set<Skill> set = EnumSet.noneOf(Skill.class);
        for (Map.Entry<Skill, JCheckBox> e : skillBoxes.entrySet()) if (e.getValue().isSelected()) set.add(e.getKey());
        return set;
    }

    private Set<DutyRole> checkedDuties() {
        Set<DutyRole> set = EnumSet.noneOf(DutyRole.class);
        for (Map.Entry<DutyRole, JCheckBox> e : dutyBoxes.entrySet()) if (e.getValue().isSelected()) set.add(e.getKey());
        return set;
    }
}
