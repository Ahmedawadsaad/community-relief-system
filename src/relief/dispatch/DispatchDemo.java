package relief.dispatch;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class DispatchDemo {

    private final JFrame frame =
            new JFrame("Community Relief - Volunteer Dispatch");

    private final JComboBox<String> strategyChoice =
            new JComboBox<>(new String[]{
                    "Skill-Based Matching",
                    "Urgency-First Matching"
            });

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Request ID",
                            "Request",
                            "Urgency",
                            "Required Skills",
                            "Volunteer",
                            "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable resultsTable = new JTable(tableModel);

    private final JTextArea summary = new JTextArea(8, 50);

    private final List<Volunteer> volunteers =
            createVolunteers();

    private final List<DispatchRequest> requests =
            createRequests();

            private final VolunteerMatchingService matchingService =
        new VolunteerMatchingService(
                new SkillBasedMatchingStrategy()
        );

private final MatchingEngine matchingEngine =
        new MatchingEngine(matchingService);


    public DispatchDemo() {

        // Top panel
        JPanel topPanel = new JPanel();

        topPanel.add(new JLabel("Select Matching Strategy:"));
        topPanel.add(strategyChoice);

        JButton runButton = new JButton("Run Matching");

        topPanel.add(runButton);

        runButton.addActionListener(e -> runMatching());


        // Results table
        JScrollPane tableScroll =
                new JScrollPane(resultsTable);


        // Summary section
        summary.setEditable(false);
        summary.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane summaryScroll =
                new JScrollPane(summary);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBorder(
                BorderFactory.createTitledBorder("Matching Summary")
        );

        bottomPanel.add(summaryScroll, BorderLayout.CENTER);


        // Main window
        frame.setLayout(new BorderLayout(10, 10));

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(tableScroll, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.setSize(950, 600);

        frame.setLocationRelativeTo(null);

        frame.setVisible(true);

        runMatching();
    }


    // Create sample volunteers
    private List<Volunteer> createVolunteers() {

        List<Volunteer> volunteers = new ArrayList<>();

        volunteers.add(
                new Volunteer(
                        "V001",
                        "Amal",
                        EnumSet.of(
                                Skill.LOGISTICS,
                                Skill.SHELTER_SUPPORT
                        ),
                        true
                )
        );

        volunteers.add(
                new Volunteer(
                        "V002",
                        "Bassem",
                        EnumSet.of(
                                Skill.LOGISTICS,
                                Skill.FIRST_AID
                        ),
                        true
                )
        );

        volunteers.add(
                new Volunteer(
                        "V003",
                        "Nour",
                        EnumSet.of(
                                Skill.FOOD_DISTRIBUTION
                        ),
                        true
                )
        );

        volunteers.add(
                new Volunteer(
                        "V004",
                        "Layla",
                        EnumSet.of(
                                Skill.MEDICAL_AID
                        ),
                        true
                )
        );

        return volunteers;
    }


    // Create sample relief requests
    private List<DispatchRequest> createRequests() {

        List<DispatchRequest> requests = new ArrayList<>();

        requests.add(
                new DispatchRequest(
                        "R001",
                        "Logistics Support",
                        EnumSet.of(Skill.LOGISTICS),
                        Urgency.CRITICAL
                )
        );

        requests.add(
                new DispatchRequest(
                        "R002",
                        "Medical Assistance",
                        EnumSet.of(Skill.MEDICAL_AID),
                        Urgency.HIGH
                )
        );

        requests.add(
                new DispatchRequest(
                        "R003",
                        "Food Distribution",
                        EnumSet.of(Skill.FOOD_DISTRIBUTION),
                        Urgency.MEDIUM
                )
        );

        requests.add(
                new DispatchRequest(
                        "R004",
                        "Shelter Preparation",
                        EnumSet.of(Skill.SHELTER_SUPPORT),
                        Urgency.LOW
                )
        );

        return requests;
    }


    // Execute selected matching strategy
    private void runMatching() {

        MatchingStrategy strategy;

        if (strategyChoice.getSelectedIndex() == 0) {

            strategy = new SkillBasedMatchingStrategy();

        } else {

            strategy = new UrgencyFirstMatchingStrategy();
        }



matchingService.setStrategy(strategy);


MatchingEngine engine = matchingEngine;


        MatchingResult result =
                engine.runMatching(volunteers, requests);


        tableModel.setRowCount(0);


        for (DispatchRequest request : requests) {

            Volunteer volunteer =
                    result.getAssignments().get(request);

            String volunteerName =
                    volunteer == null
                            ? "None"
                            : volunteer.getName();

            String status =
                    volunteer == null
                            ? "UNASSIGNED"
                            : "ASSIGNED";

            tableModel.addRow(new Object[]{

                    request.getRequestId(),

                    request.getDescription(),

                    request.getUrgency(),

                    request.getRequiredSkills(),

                    volunteerName,

                    status
            });
        }


        // Display summary
        StringBuilder text = new StringBuilder();

        text.append("SELECTED STRATEGY: ")
                .append(strategyChoice.getSelectedItem())
                .append("\n\n");

        text.append("Total Requests: ")
                .append(requests.size())
                .append("\n");

        text.append("Successfully Assigned: ")
                .append(result.getAssignedCount())
                .append("\n");

        text.append("Unassigned Requests: ")
                .append(result.getUnassignedCount())
                .append("\n\n");

        text.append("ASSIGNMENT DETAILS\n");

        text.append("------------------------------\n");

        for (VolunteerAssignment assignment :
                engine.createAssignments(result)) {

            text.append("Assignment ID: ")
                    .append(assignment.getAssignmentId())
                    .append("\n");

            text.append("Volunteer: ")
                    .append(assignment.getVolunteer().getName())
                    .append("\n");

            text.append("Request: ")
                    .append(assignment.getRequest().getDescription())
                    .append("\n");

            text.append("------------------------------\n");
        }

        summary.setText(text.toString());
    }


    // Start application
    public static void main(String[] args) {

        SwingUtilities.invokeLater(DispatchDemo::new);

    }
}