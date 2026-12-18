package relief.ui;

import relief.app.ReliefOperations;
import relief.dispatch.Skill;
import relief.dispatch.Volunteer;
import relief.people.DutyRole;
import relief.people.PartnerOrganization;
import relief.people.Permission;
import relief.people.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class PeoplePanel extends ReliefPanel {
    private DefaultTableModel partners = Ui.model("ID", "Partner", "Contact", "Record format", "Active");
    private DefaultTableModel volunteers = Ui.model("ID", "Name", "Skills", "Duties", "Availability", "Free now");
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
            button("Register volunteer", Permission.MANAGE_PEOPLE),
            button("Set duties of selected", Permission.MANAGE_PEOPLE)), BorderLayout.SOUTH);
        JPanel volunteerBox = new JPanel(new BorderLayout(6, 6));
        volunteerBox.add(new JScrollPane(volunteerTable), BorderLayout.CENTER);
        volunteerBox.add(volunteerSide, BorderLayout.EAST);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            Ui.titled("Partner organizations", partnerBox), Ui.titled("Volunteers", volunteerBox));
        split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);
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
    }

    @Override
    protected void buttonClicked(String name) throws Exception {
        if (name.equals("Add partner")) {
            addPartner();
        } else if (name.equals("Activate / deactivate")) {
            togglePartner();
        } else if (name.equals("Register volunteer")) {
            registerVolunteer();
        } else if (name.equals("Set duties of selected")) {
            updateDuties();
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
