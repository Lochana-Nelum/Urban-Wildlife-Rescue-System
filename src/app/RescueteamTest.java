package app;

import model.Rescueteam;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RescueteamTest {

    public static void main(String[] args) {

        System.out.println("RESCUE TEAM TESTS");
        System.out.println("----------------------------");

        // TEST 1: Create a valid rescue team
        try {
            Rescueteam team = new Rescueteam(
                    "TEAM-001",
                    "Wildlife Rescue Team",
                    Arrays.asList("John", "David"),
                    Arrays.asList("Elephant", "Deer"),
                    Arrays.asList("First Aid", "Animal Handling"),
                    Collections.emptyList(),
                    "Available",
                    3
            );

            System.out.println("TEST 1 PASSED: Valid rescue team created.");

        } catch (Exception e) {
            System.out.println("TEST 1 FAILED: " + e.getMessage());
        }

        // TEST 2: Reject empty team ID
        try {
            new Rescueteam(
                    "", "Rescue Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 3
            );

            System.out.println("TEST 2 FAILED: Empty team ID accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 2 PASSED: Empty team ID rejected.");
        }

        // TEST 3: Reject empty team name
        try {
            new Rescueteam(
                    "TEAM-002", "",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 3
            );

            System.out.println("TEST 3 FAILED: Empty team name accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 3 PASSED: Empty team name rejected.");
        }

        // TEST 4: Reject empty team members
        try {
            new Rescueteam(
                    "TEAM-003", "Rescue Team",
                    Collections.emptyList(),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 3
            );

            System.out.println("TEST 4 FAILED: Empty team members accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 4 PASSED: Empty team members rejected.");
        }

        // TEST 5: Reject empty animal categories
        try {
            new Rescueteam(
                    "TEAM-004", "Rescue Team",
                    Arrays.asList("John"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 3
            );

            System.out.println("TEST 5 FAILED: Empty animal categories accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 5 PASSED: Empty animal categories rejected.");
        }

        // TEST 6: Reject zero maximum incidents
        try {
            new Rescueteam(
                    "TEAM-005", "Rescue Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 0
            );

            System.out.println("TEST 6 FAILED: Zero maximum incidents accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 6 PASSED: Zero maximum incidents rejected.");
        }

        // TEST 7: Check team availability
        try {
            Rescueteam team = new Rescueteam(
                    "TEAM-006", "Rescue Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 2
            );

            if (team.isAvailable()) {
                System.out.println("TEST 7 PASSED: Available team recognised.");
            } else {
                System.out.println("TEST 7 FAILED: Team should be available.");
            }

        } catch (Exception e) {
            System.out.println("TEST 7 FAILED: " + e.getMessage());
        }

        // TEST 8: Assign an incident
        try {
            Rescueteam team = new Rescueteam(
                    "TEAM-007", "Rescue Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 2
            );

            team.assignIncident();

            if (team.getCurrentWorkload() == 1) {
                System.out.println("TEST 8 PASSED: Incident assigned successfully.");
            } else {
                System.out.println("TEST 8 FAILED: Workload not updated.");
            }

        } catch (Exception e) {
            System.out.println("TEST 8 FAILED: " + e.getMessage());
        }

        // TEST 9: Complete an incident
        try {
            Rescueteam team = new Rescueteam(
                    "TEAM-008", "Rescue Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 2
            );

            team.assignIncident();
            team.completeIncident();

            if (team.getCurrentWorkload() == 0) {
                System.out.println("TEST 9 PASSED: Incident completed successfully.");
            } else {
                System.out.println("TEST 9 FAILED: Workload not reduced.");
            }

        } catch (Exception e) {
            System.out.println("TEST 9 FAILED: " + e.getMessage());
        }

        // TEST 10: Reject assignment when maximum workload is reached
        try {
            Rescueteam team = new Rescueteam(
                    "TEAM-009", "Rescue Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 1
            );

            team.assignIncident();
            team.assignIncident();

            System.out.println("TEST 10 FAILED: Maximum workload exceeded.");

        } catch (IllegalStateException e) {
            System.out.println("TEST 10 PASSED: Maximum workload restriction works.");
        }

        // TEST 11: Reject negative workload
        try {
            Rescueteam team = new Rescueteam(
                    "TEAM-010", "Rescue Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 2
            );

            team.setCurrentWorkload(-1);

            System.out.println("TEST 11 FAILED: Negative workload accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 11 PASSED: Negative workload rejected.");
        }

        // TEST 12: Test defensive copying of team members
        try {
            List<String> members = Arrays.asList("John", "David");

            Rescueteam team = new Rescueteam(
                    "TEAM-011", "Rescue Team",
                    members,
                    Arrays.asList("Elephant"),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    "Available", 2
            );

            List<String> retrievedMembers = team.getTeamMembers();
            retrievedMembers.clear();

            if (team.getTeamMembers().size() == 2) {
                System.out.println("TEST 12 PASSED: Original team members protected.");
            } else {
                System.out.println("TEST 12 FAILED: Original team members changed.");
            }

        } catch (Exception e) {
            System.out.println("TEST 12 FAILED: " + e.getMessage());
        }

        System.out.println("----------------------------");
        System.out.println("RESCUE TEAM TESTS COMPLETED");
    }
}