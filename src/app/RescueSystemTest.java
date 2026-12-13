package app;

import manager.RescueCoordinator;
import model.Rescueteam;
import model.RescueIncident;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class RescueSystemTest {

    public static void main(String[] args) {

        System.out.println("URBAN WILDLIFE RESCUE SYSTEM");
        System.out.println("----------------------------");

        // 1. Create an initial rescue team
        Rescueteam team = new Rescueteam(
                "TEAM001",
                "Wildlife Rescue Team",
                Arrays.asList("Kamal", "Nimal"),
                Arrays.asList("Elephant"),
                Arrays.asList("First Aid"),
                Collections.emptyList(),
                "Available",
                3
        );

        List<Rescueteam> teams = Arrays.asList(team);

        // 2. Create rescue coordinator
        try (RescueCoordinator coordinator =
                     new RescueCoordinator(teams)) {

            // 3. Register a new rescue incident
            RescueIncident incident = coordinator.reportIncident(
                    "Elephant",
                    "Injured",
                    2,
                    "First aid required",
                    "Kurunegala",
                    false,
                    "Two injured elephants found",
                    "0771234567",
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            String incidentId = incident.getIncidentId();

            // 4. Display incident details
            System.out.println("\nINCIDENT DETAILS");
            System.out.println("----------------------------");

            System.out.println("Incident ID: " + incidentId);

            System.out.println("Animal: "
                    + incident.getAnimal().getAnimalType());

            System.out.println("Condition: "
                    + incident.getAnimal().getCondition());

            System.out.println("Location: "
                    + incident.getLocation());

            System.out.println("Priority: "
                    + coordinator.getIncidentPriority(incidentId));

            System.out.println("Initial Status: "
                    + coordinator.getIncidentStatus(incidentId));

            // 5. Find suitable rescue teams
            System.out.println("\nSUITABLE RESCUE TEAMS");
            System.out.println("----------------------------");

            List<Rescueteam> suitableTeams =
                    coordinator.findSuitableTeamsAsync(incidentId).join();

            if (suitableTeams.isEmpty()) {

                System.out.println(
                        "No suitable rescue team is currently available.");

                System.out.println(
                        "Incident remains Pending Assignment.");

            } else {

                for (Rescueteam suitableTeam : suitableTeams) {

                    System.out.println(
                            "Team ID: " + suitableTeam.getTeamId());

                    System.out.println(
                            "Team Name: " + suitableTeam.getTeamName());

                    System.out.println(
                            "Current Workload: "
                                    + suitableTeam.getCurrentWorkload());

                    System.out.println();
                }

                // 6. Coordinator selects the most suitable team
                Rescueteam selectedTeam = suitableTeams.get(0);

                System.out.println("COORDINATOR TEAM ASSIGNMENT");
                System.out.println("----------------------------");

                coordinator.assignTeam(
                        incidentId,
                        selectedTeam.getTeamId()
                );

                System.out.println(
                        "Assigned Team: " + selectedTeam.getTeamName());

                System.out.println(
                        "Updated Status: "
                                + coordinator.getIncidentStatus(incidentId));

                // 7. Display team workload
                Rescueteam assignedTeam =
                        coordinator.getAssignedTeam(incidentId);

                System.out.println("\nTEAM WORKLOAD");
                System.out.println("----------------------------");

                System.out.println(
                        "Current Workload: "
                                + assignedTeam.getCurrentWorkload());

                // 8. Update incident status
                coordinator.updateIncidentStatus(
                        incidentId,
                        "In Progress"
                );

                System.out.println("\nRescue operation started.");

                // 9. Complete rescue incident
                coordinator.updateIncidentStatus(
                        incidentId,
                        "Completed"
                );

                System.out.println("Rescue operation completed.");

                System.out.println(
                        "Updated Status: "
                                + coordinator.getIncidentStatus(incidentId));

                // 10. Check updated workload
                System.out.println("\nUPDATED TEAM WORKLOAD");
                System.out.println("----------------------------");

                System.out.println(
                        "Current Workload: "
                                + assignedTeam.getCurrentWorkload());
            }

            // 11. Test concurrent priority calculations
            System.out.println("\nCONCURRENT PRIORITY CALCULATION");
            System.out.println("----------------------------");

            CompletableFuture<Map<String, String>> priorityTask =
                    coordinator.calculatePrioritiesAsync();

            Map<String, String> priorities = priorityTask.join();

            for (Map.Entry<String, String> entry :
                    priorities.entrySet()) {

                System.out.println(
                        entry.getKey() + " : " + entry.getValue());
            }

            // 12. Generate reports
            coordinator.generatePendingReport("pending_report.csv");

            coordinator.generateCompletedReport("completed_report.csv");

            System.out.println("\nReports generated successfully!");

            // 13. Final system information
            System.out.println("\nFINAL INCIDENT INFORMATION");
            System.out.println("----------------------------");

            System.out.println("Incident ID: " + incidentId);

            System.out.println("Final Status: "
                    + coordinator.getIncidentStatus(incidentId));

            System.out.println("Final Priority: "
                    + coordinator.getIncidentPriority(incidentId));

            System.out.println("\nTEST COMPLETED SUCCESSFULLY");
        }
    }
}