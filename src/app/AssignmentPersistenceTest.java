package app;

import manager.IncidentManager;
import model.Animal;
import model.Rescueteam;
import model.RescueIncident;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class AssignmentPersistenceTest {

    public static void main(String[] args) {

        System.out.println("ASSIGNMENT PERSISTENCE TEST");
        System.out.println("------------------------------");

        // 1. Create an initial rescue team
        Rescueteam initialTeam = new Rescueteam(
                "TEAM001",
                "Wildlife Rescue Team",
                Arrays.asList("Kamal", "Nimal"),
                Arrays.asList("Elephant"),
                Arrays.asList("First Aid"),
                Collections.emptyList(),
                "Available",
                3
        );

        // 2. Create the first IncidentManager
        IncidentManager firstManager =
                new IncidentManager(
                        Collections.singletonList(initialTeam)
                );

        // 3. Register a new incident
        Animal animal = new Animal(
                "Elephant",
                "Injured",
                1,
                "First aid required"
        );

        RescueIncident incident = firstManager.registerIncident(
                animal,
                "Kurunegala",
                false,
                "Elephant needs rescue",
                "0771234567",
                Arrays.asList("First Aid"),
                Collections.emptyList()
        );

        String incidentId = incident.getIncidentId();

        System.out.println(
                "Incident registered: " + incidentId);

        System.out.println(
                "Initial status: "
                        + firstManager.getIncidentStatus(incidentId));

        // 4. Find suitable rescue teams
        List<Rescueteam> suitableTeams =
                firstManager.findSuitableTeams(incidentId);

        System.out.println("\nSUITABLE TEAM SEARCH");
        System.out.println("------------------------------");

        if (suitableTeams.isEmpty()) {

            System.out.println(
                    "TEST FAILED: No suitable team available.");

            return;
        }

        // 5. Coordinator selects the most suitable team
        Rescueteam selectedTeam = suitableTeams.get(0);

        firstManager.assignTeam(
                incidentId,
                selectedTeam.getTeamId()
        );

        // Retrieve the actual assigned team
        Rescueteam originallyAssignedTeam =
                firstManager.getAssignedTeam(incidentId);

        int originalWorkload =
                originallyAssignedTeam.getCurrentWorkload();

        System.out.println(
                "Assigned team: "
                        + originallyAssignedTeam.getTeamName());

        System.out.println(
                "Original workload: " + originalWorkload);

        System.out.println(
                "Incident status: "
                        + firstManager.getIncidentStatus(incidentId));

        // 6. Simulate application restart
        System.out.println(
                "\nSimulating application restart...");

        Rescueteam newTeamInput = new Rescueteam(
                "TEAM001",
                "Wildlife Rescue Team",
                Arrays.asList("Kamal", "Nimal"),
                Arrays.asList("Elephant"),
                Arrays.asList("First Aid"),
                Collections.emptyList(),
                "Available",
                3
        );

        IncidentManager restartedManager =
                new IncidentManager(
                        Collections.singletonList(newTeamInput)
                );

        // 7. Retrieve the restored assignment
        Rescueteam restoredTeam =
                restartedManager.getAssignedTeam(incidentId);

        System.out.println("\nASSIGNMENT RESTORATION");
        System.out.println("------------------------------");

        if (restoredTeam != null) {

            System.out.println(
                    "TEST PASSED: Team assignment restored.");

            System.out.println(
                    "Restored team: "
                            + restoredTeam.getTeamName());

        } else {

            System.out.println(
                    "TEST FAILED: Team assignment not restored.");

            return;
        }

        // 8. Verify restored workload
        int restoredWorkload =
                restoredTeam.getCurrentWorkload();

        System.out.println(
                "Original workload: " + originalWorkload);

        System.out.println(
                "Restored workload: " + restoredWorkload);

        if (restoredWorkload == originalWorkload) {

            System.out.println(
                    "TEST PASSED: Team workload restored correctly.");

        } else {

            System.out.println(
                    "TEST FAILED: Team workload does not match.");
        }

        // 9. Verify restored incident status
        String restoredStatus =
                restartedManager.getIncidentStatus(incidentId);

        System.out.println(
                "Restored incident status: " + restoredStatus);

        if ("Assigned".equalsIgnoreCase(restoredStatus)) {

            System.out.println(
                    "TEST PASSED: Incident status restored.");

        } else {

            System.out.println(
                    "TEST FAILED: Incident status not restored.");
        }

        // 10. Complete the incident
        restartedManager.updateIncidentStatus(
                incidentId,
                "Completed"
        );

        System.out.println("\nINCIDENT COMPLETION");
        System.out.println("------------------------------");

        System.out.println(
                "Final status: "
                        + restartedManager.getIncidentStatus(incidentId));

        System.out.println(
                "Final team workload: "
                        + restoredTeam.getCurrentWorkload());

        if (restoredTeam.getCurrentWorkload() == originalWorkload - 1) {

            System.out.println(
                    "TEST PASSED: Workload released after completion.");

        } else {

            System.out.println(
                    "TEST FAILED: Workload was not released correctly.");
        }

        System.out.println(
                "\nASSIGNMENT PERSISTENCE TEST COMPLETED");
    }
}