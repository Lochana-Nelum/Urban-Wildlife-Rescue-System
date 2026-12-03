package app;

import manager.RescueCoordinator;
import model.Equipment;
import model.RescueIncident;
import model.Rescueteam;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RescueSystemTest {

    public static void main(String[] args) {

        System.out.println("URBAN WILDLIFE RESCUE SYSTEM");
        System.out.println("----------------------------");

        // 1. Create a rescue team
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

        // 2. Create the rescue team list
        List<Rescueteam> teams = Arrays.asList(team);

        // 3. Create rescue coordinator
        RescueCoordinator coordinator = new RescueCoordinator(teams);

        // 4. Register a new rescue incident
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

        // 5. Display incident details
        System.out.println("\nINCIDENT DETAILS");
        System.out.println("----------------------------");

        System.out.println("Incident ID: "
                + incident.getIncidentId());

        System.out.println("Animal: "
                + incident.getAnimal().getAnimalType());

        System.out.println("Location: "
                + incident.getLocation());

        System.out.println("Priority: "
                + coordinator.getIncidentPriority(
                incident.getIncidentId()));

        System.out.println("Status: "
                + coordinator.getIncidentStatus(
                incident.getIncidentId()));

        // 6. Display assigned rescue team
        Rescueteam assignedTeam =
                coordinator.getAssignedTeam(incident.getIncidentId());

        if (assignedTeam != null) {
            System.out.println("Assigned Team: "
                    + assignedTeam.getTeamName());
        } else {
            System.out.println("No suitable team available.");
        }

        // 7. Display current team workload
        System.out.println("\nTEAM WORKLOAD");
        System.out.println("----------------------------");

        System.out.println("Current Workload: "
                + team.getCurrentWorkload());

        // 8. Complete the rescue incident
        coordinator.updateIncidentStatus(
                incident.getIncidentId(),
                "Completed"
        );

        // 9. Generate pending and completed reports
        coordinator.generatePendingReport("pending_report.csv");

        coordinator.generateCompletedReport("completed_report.csv");

        System.out.println("\nReports generated successfully!");

        // 10. Display updated incident information
        System.out.println("\nAFTER COMPLETING INCIDENT");
        System.out.println("----------------------------");

        System.out.println("Updated Status: "
                + coordinator.getIncidentStatus(
                incident.getIncidentId()));

        System.out.println("Updated Team Workload: "
                + team.getCurrentWorkload());

        System.out.println("\nTEST COMPLETED SUCCESSFULLY");
    }
}