package app;

import manager.RescueCoordinator;
import model.Rescueteam;
import model.RescueIncident;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ConcurrencyTest {

    public static void main(String[] args) {

        System.out.println("URBAN WILDLIFE RESCUE SYSTEM");
        System.out.println("CONCURRENCY TEST");
        System.out.println("-----------------------------------");

        // 1. Create a rescue team
        Rescueteam team = new Rescueteam(
                "TEAM001",
                "Wildlife Rescue Team",
                Arrays.asList("Kamal", "Nimal"),
                Arrays.asList("Elephant"),
                Arrays.asList("First Aid"),
                Collections.emptyList(),
                "Available",
                10
        );

        List<Rescueteam> teams = Arrays.asList(team);

        // 2. Create rescue coordinator
        try (RescueCoordinator coordinator =
                     new RescueCoordinator(teams)) {

            // =================================================
            // TEST 1: CONCURRENT INCIDENT REPORTING
            // =================================================

            System.out.println("\nTEST 1: CONCURRENT INCIDENT REPORTING");
            System.out.println("-----------------------------------");

            List<CompletableFuture<RescueIncident>> reportTasks =
                    new ArrayList<>();

            // Submit five incident reports asynchronously
            for (int i = 1; i <= 5; i++) {

                final int reportNumber = i;

                CompletableFuture<RescueIncident> task =
                        coordinator.reportIncidentAsync(
                                "Elephant",
                                "Injured",
                                1,
                                "First aid required",
                                "Kurunegala",
                                false,
                                "Rescue incident " + reportNumber,
                                "0771234567",
                                Arrays.asList("First Aid"),
                                Collections.emptyList()
                        );

                reportTasks.add(task);

                System.out.println(
                        "Submitted incident report " + reportNumber);
            }

            // Wait for all reports to finish
            CompletableFuture.allOf(
                    reportTasks.toArray(new CompletableFuture[0])
            ).join();

            // Collect generated incident IDs
            Set<String> incidentIds = new HashSet<>();

            List<RescueIncident> newIncidents = new ArrayList<>();

            for (CompletableFuture<RescueIncident> task : reportTasks) {

                RescueIncident incident = task.join();

                newIncidents.add(incident);

                incidentIds.add(incident.getIncidentId());

                System.out.println(
                        "Registered Incident: "
                                + incident.getIncidentId());
            }

            // Verify unique IDs
            System.out.println("\nREPORTING RESULTS");
            System.out.println("----------------------------");

            System.out.println(
                    "Reports submitted: " + reportTasks.size());

            System.out.println(
                    "Unique incident IDs: " + incidentIds.size());

            if (incidentIds.size() == reportTasks.size()) {

                System.out.println(
                        "SUCCESS: All incidents received unique IDs.");

            } else {

                System.out.println(
                        "ERROR: Duplicate incident IDs detected.");
            }

            // =================================================
            // TEST 2: CONCURRENT PRIORITY CALCULATION
            // =================================================

            System.out.println("\nTEST 2: CONCURRENT PRIORITY CALCULATION");
            System.out.println("-----------------------------------");

            CompletableFuture<Map<String, String>> priorityTask =
                    coordinator.calculatePrioritiesAsync();

            Map<String, String> priorities = priorityTask.join();

            for (RescueIncident incident : newIncidents) {

                String priority = priorities.get(
                        incident.getIncidentId());

                System.out.println(
                        incident.getIncidentId()
                                + " -> Priority: " + priority);
            }

            System.out.println(
                    "\nPriority calculations completed.");

            // =================================================
            // TEST 3: CONCURRENT RESCUE TEAM SEARCHING
            // =================================================

            System.out.println("\nTEST 3: CONCURRENT RESCUE TEAM SEARCHING");
            System.out.println("-----------------------------------");

            CompletableFuture<Map<String, List<Rescueteam>>>
                    teamSearchTask =
                    coordinator.searchTeamsForPendingIncidentsAsync();

            Map<String, List<Rescueteam>> searchResults =
                    teamSearchTask.join();

            // Display recommendations for the five new incidents
            for (RescueIncident incident : newIncidents) {

                List<Rescueteam> suitableTeams =
                        searchResults.get(incident.getIncidentId());

                System.out.println(
                        "\nIncident: " + incident.getIncidentId());

                if (suitableTeams == null || suitableTeams.isEmpty()) {

                    System.out.println(
                            "No suitable rescue team available.");

                } else {

                    System.out.println("Suitable teams:");

                    for (Rescueteam suitableTeam : suitableTeams) {

                        System.out.println(
                                suitableTeam.getTeamId()
                                        + " - "
                                        + suitableTeam.getTeamName()
                                        + " (Workload: "
                                        + suitableTeam.getCurrentWorkload()
                                        + ")");
                    }
                }
            }

            System.out.println(
                    "\nTeam searching completed.");

            // =================================================
            // FINAL RESULTS
            // =================================================

            System.out.println("\nFINAL CONCURRENCY TEST RESULTS");
            System.out.println("-----------------------------------");

            System.out.println(
                    "New incidents registered: "
                            + newIncidents.size());

            System.out.println(
                    "Unique incident IDs generated: "
                            + incidentIds.size());

            System.out.println(
                    "Priority results generated: "
                            + priorities.size());

            System.out.println(
                    "Pending incident searches completed: "
                            + searchResults.size());

            System.out.println(
                    "\nCONCURRENCY TEST COMPLETED SUCCESSFULLY");
        }
    }
}