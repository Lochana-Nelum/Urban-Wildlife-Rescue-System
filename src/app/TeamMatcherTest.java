package app;

import model.Animal;
import model.Equipment;
import model.Rescueteam;
import model.RescueIncident;
import service.TeamMatcher;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TeamMatcherTest {

    public static void main(String[] args) {

        TeamMatcher matcher = new TeamMatcher();

        System.out.println("TEAM MATCHER TESTS");
        System.out.println("----------------------------");

        // Common test data
        Animal animal = new Animal(
                "Elephant",
                "Injured",
                1,
                "First aid required"
        );

        RescueIncident incident = new RescueIncident(
                "INC-001",
                animal,
                "Kurunegala",
                false,
                "Injured elephant",
                "0771234567",
                "Low"
        );

        List<String> requiredSkills =
                Arrays.asList("First Aid");

        List<String> requiredEquipment =
                Arrays.asList("First Aid Kit");

        // TEST 1: Find a suitable team
        try {

            Rescueteam team = createTeam(
                    "TEAM-001",
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Arrays.asList(createEquipment("First Aid Kit", 5, true)),
                    "Available",
                    3,
                    0
            );

            List<Rescueteam> results = matcher.findSuitableTeams(
                    incident,
                    Arrays.asList(team),
                    requiredSkills,
                    requiredEquipment
            );

            if (results.size() == 1 && results.get(0) == team) {

                System.out.println(
                        "TEST 1 PASSED: Suitable team found.");

            } else {

                System.out.println(
                        "TEST 1 FAILED: Suitable team not found.");
            }

        } catch (Exception e) {

            System.out.println("TEST 1 FAILED: " + e.getMessage());
        }

        // TEST 2: Reject incompatible animal category
        try {

            Rescueteam team = createTeam(
                    "TEAM-002",
                    Arrays.asList("Bird"),
                    Arrays.asList("First Aid"),
                    Arrays.asList(createEquipment("First Aid Kit", 5, true)),
                    "Available",
                    3,
                    0
            );

            List<Rescueteam> results = matcher.findSuitableTeams(
                    incident,
                    Arrays.asList(team),
                    requiredSkills,
                    requiredEquipment
            );

            if (results.isEmpty()) {

                System.out.println(
                        "TEST 2 PASSED: Incompatible animal team rejected.");

            } else {

                System.out.println(
                        "TEST 2 FAILED: Incompatible team selected.");
            }

        } catch (Exception e) {

            System.out.println("TEST 2 FAILED: " + e.getMessage());
        }

        // TEST 3: Reject team without required skills
        try {

            Rescueteam team = createTeam(
                    "TEAM-003",
                    Arrays.asList("Elephant"),
                    Arrays.asList("Animal Handling"),
                    Arrays.asList(createEquipment("First Aid Kit", 5, true)),
                    "Available",
                    3,
                    0
            );

            List<Rescueteam> results = matcher.findSuitableTeams(
                    incident,
                    Arrays.asList(team),
                    requiredSkills,
                    requiredEquipment
            );

            if (results.isEmpty()) {

                System.out.println(
                        "TEST 3 PASSED: Missing required skills rejected.");

            } else {

                System.out.println(
                        "TEST 3 FAILED: Team without skills selected.");
            }

        } catch (Exception e) {

            System.out.println("TEST 3 FAILED: " + e.getMessage());
        }

        // TEST 4: Reject team without required equipment
        try {

            Rescueteam team = createTeam(
                    "TEAM-004",
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Collections.emptyList(),
                    "Available",
                    3,
                    0
            );

            List<Rescueteam> results = matcher.findSuitableTeams(
                    incident,
                    Arrays.asList(team),
                    requiredSkills,
                    requiredEquipment
            );

            if (results.isEmpty()) {

                System.out.println(
                        "TEST 4 PASSED: Missing equipment rejected.");

            } else {

                System.out.println(
                        "TEST 4 FAILED: Team without equipment selected.");
            }

        } catch (Exception e) {

            System.out.println("TEST 4 FAILED: " + e.getMessage());
        }

        // TEST 5: Reject unavailable team
        try {

            Rescueteam team = createTeam(
                    "TEAM-005",
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Arrays.asList(createEquipment("First Aid Kit", 5, true)),
                    "Unavailable",
                    3,
                    0
            );

            List<Rescueteam> results = matcher.findSuitableTeams(
                    incident,
                    Arrays.asList(team),
                    requiredSkills,
                    requiredEquipment
            );

            if (results.isEmpty()) {

                System.out.println(
                        "TEST 5 PASSED: Unavailable team rejected.");

            } else {

                System.out.println(
                        "TEST 5 FAILED: Unavailable team selected.");
            }

        } catch (Exception e) {

            System.out.println("TEST 5 FAILED: " + e.getMessage());
        }

        // TEST 6: Rank teams according to workload
        try {

            Rescueteam teamA = createTeam(
                    "TEAM-006",
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Arrays.asList(createEquipment("First Aid Kit", 5, true)),
                    "Available",
                    3,
                    2
            );

            Rescueteam teamB = createTeam(
                    "TEAM-007",
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Arrays.asList(createEquipment("First Aid Kit", 5, true)),
                    "Available",
                    3,
                    0
            );

            List<Rescueteam> results = matcher.findSuitableTeams(
                    incident,
                    Arrays.asList(teamA, teamB),
                    requiredSkills,
                    requiredEquipment
            );

            if (results.size() == 2
                    && results.get(0) == teamB
                    && results.get(1) == teamA) {

                System.out.println(
                        "TEST 6 PASSED: Teams ranked by lowest workload.");

            } else {

                System.out.println(
                        "TEST 6 FAILED: Incorrect team ranking.");
            }

        } catch (Exception e) {

            System.out.println("TEST 6 FAILED: " + e.getMessage());
        }

        // TEST 7: No suitable team available
        try {

            List<Rescueteam> results = matcher.findSuitableTeams(
                    incident,
                    Collections.emptyList(),
                    requiredSkills,
                    requiredEquipment
            );

            if (results.isEmpty()) {

                System.out.println(
                        "TEST 7 PASSED: No suitable team returned.");

            } else {

                System.out.println(
                        "TEST 7 FAILED: Unexpected team returned.");
            }

        } catch (Exception e) {

            System.out.println("TEST 7 FAILED: " + e.getMessage());
        }

        // TEST 8: Reject null incident
        try {

            matcher.findSuitableTeams(
                    null,
                    Collections.emptyList(),
                    requiredSkills,
                    requiredEquipment
            );

            System.out.println(
                    "TEST 8 FAILED: Null incident accepted.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 8 PASSED: Null incident rejected.");
        }

        // TEST 9: Reject null required skills
        try {

            matcher.findSuitableTeams(
                    incident,
                    Collections.emptyList(),
                    null,
                    requiredEquipment
            );

            System.out.println(
                    "TEST 9 FAILED: Null skills accepted.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 9 PASSED: Null skills rejected.");
        }

        // TEST 10: Verify matching does not automatically assign
        try {

            Rescueteam team = createTeam(
                    "TEAM-010",
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Arrays.asList(createEquipment("First Aid Kit", 5, true)),
                    "Available",
                    3,
                    0
            );

            matcher.findSuitableTeams(
                    incident,
                    Arrays.asList(team),
                    requiredSkills,
                    requiredEquipment
            );

            if (team.getCurrentWorkload() == 0) {

                System.out.println(
                        "TEST 10 PASSED: Matching does not assign workload.");

            } else {

                System.out.println(
                        "TEST 10 FAILED: Workload changed during matching.");
            }

        } catch (Exception e) {

            System.out.println("TEST 10 FAILED: " + e.getMessage());
        }

        System.out.println("----------------------------");
        System.out.println("TEAM MATCHER TESTS COMPLETED");
    }

    // Helper method to create equipment
    private static Equipment createEquipment(
            String name,
            int quantity,
            boolean available) {

        return new Equipment(
                "EQ-001",
                name,
                "Test equipment",
                quantity,
                available
        );
    }

    // Helper method to create rescue teams
    private static Rescueteam createTeam(
            String teamId,
            List<String> categories,
            List<String> skills,
            List<Equipment> equipment,
            String status,
            int maximumWorkload,
            int currentWorkload) {

        Rescueteam team = new Rescueteam(
                teamId,
                "Test Rescue Team",
                Arrays.asList("John", "David"),
                categories,
                skills,
                equipment,
                status,
                maximumWorkload
        );

        team.setCurrentWorkload(currentWorkload);

        return team;
    }
}