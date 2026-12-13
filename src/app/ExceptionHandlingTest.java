package app;

import manager.IncidentManager;
import model.Animal;
import model.Rescueteam;
import model.RescueIncident;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ExceptionHandlingTest {

    public static void main(String[] args) {

        System.out.println("EXCEPTION HANDLING TESTS");
        System.out.println("------------------------------");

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

        List<Rescueteam> teams =
                Collections.singletonList(initialTeam);

        IncidentManager manager = new IncidentManager(teams);

        // TEST 1: Null animal
        try {

            manager.registerIncident(
                    null,
                    "Kurunegala",
                    false,
                    "Animal rescue",
                    "0771234567",
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            System.out.println("TEST 1 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 1 PASSED: Null animal rejected.");
        }

        // TEST 2: Null required skills
        try {

            Animal animal = new Animal(
                    "Elephant",
                    "Injured",
                    1,
                    "First aid required"
            );

            manager.registerIncident(
                    animal,
                    "Kurunegala",
                    false,
                    "Animal rescue",
                    "0771234567",
                    null,
                    Collections.emptyList()
            );

            System.out.println("TEST 2 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 2 PASSED: Null skills rejected.");
        }

        // TEST 3: Null required equipment
        try {

            Animal animal = new Animal(
                    "Elephant",
                    "Injured",
                    1,
                    "First aid required"
            );

            manager.registerIncident(
                    animal,
                    "Kurunegala",
                    false,
                    "Animal rescue",
                    "0771234567",
                    Collections.emptyList(),
                    null
            );

            System.out.println("TEST 3 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 3 PASSED: Null equipment rejected.");
        }

        // TEST 4: Missing location
        try {

            Animal animal = new Animal(
                    "Elephant",
                    "Injured",
                    1,
                    "First aid required"
            );

            manager.registerIncident(
                    animal,
                    "",
                    false,
                    "Animal rescue",
                    "0771234567",
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            System.out.println("TEST 4 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 4 PASSED: Missing location rejected.");
        }

        // TEST 5: Invalid incident ID
        try {

            manager.updateIncidentStatus(
                    "INVALID-ID",
                    "Completed"
            );

            System.out.println("TEST 5 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 5 PASSED: Invalid incident ID rejected.");
        }

        // TEST 6: Duplicate rescue team ID
        try {

            Rescueteam duplicateTeam = new Rescueteam(
                    "TEAM001",
                    "Duplicate Team",
                    Arrays.asList("John", "David"),
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Collections.emptyList(),
                    "Available",
                    3
            );

            manager.registerTeam(duplicateTeam);

            System.out.println("TEST 6 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 6 PASSED: Duplicate team ID rejected.");
        }

        // TEST 7: Null rescue team
        try {

            manager.registerTeam(null);

            System.out.println("TEST 7 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 7 PASSED: Null rescue team rejected.");
        }

        // TEST 8: Assigning an unavailable team
        try {

            String unavailableTeamId =
                    "UNAVAILABLE-" + System.currentTimeMillis();

            Rescueteam unavailableTeam = new Rescueteam(
                    unavailableTeamId,
                    "Unavailable Wildlife Team",
                    Arrays.asList("John", "David"),
                    Arrays.asList("UnavailableTestSpecies"),
                    Arrays.asList("First Aid"),
                    Collections.emptyList(),
                    "Unavailable",
                    3
            );

            manager.registerTeam(unavailableTeam);

            Animal animal = new Animal(
                    "UnavailableTestSpecies",
                    "Injured",
                    1,
                    "First aid required"
            );

            RescueIncident incident = manager.registerIncident(
                    animal,
                    "Kurunegala",
                    false,
                    "Unavailable team test",
                    "0771234567",
                    Collections.emptyList(),
                    Collections.emptyList()
            );

            manager.assignTeam(
                    incident.getIncidentId(),
                    unavailableTeamId
            );

            System.out.println("TEST 8 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 8 PASSED: Unavailable team rejected.");
        }

        // TEST 9: Assigning a team without required equipment
        try {

            String equipmentTeamId =
                    "EQUIPMENT-" + System.currentTimeMillis();

            Rescueteam equipmentTeam = new Rescueteam(
                    equipmentTeamId,
                    "Equipment Test Team",
                    Arrays.asList("John", "David"),
                    Arrays.asList("EquipmentTestSpecies"),
                    Arrays.asList("First Aid"),
                    Collections.emptyList(),
                    "Available",
                    3
            );

            manager.registerTeam(equipmentTeam);

            Animal animal = new Animal(
                    "EquipmentTestSpecies",
                    "Injured",
                    1,
                    "Special equipment required"
            );

            RescueIncident incident = manager.registerIncident(
                    animal,
                    "Kurunegala",
                    false,
                    "Equipment requirement test",
                    "0771234567",
                    Collections.emptyList(),
                    Arrays.asList("Rescue Carrier")
            );

            manager.assignTeam(
                    incident.getIncidentId(),
                    equipmentTeamId
            );

            System.out.println("TEST 9 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 9 PASSED: Missing equipment rejected.");
        }

        // TEST 10: Invalid team information
        try {

            new Rescueteam(
                    "",
                    "Invalid Team",
                    Arrays.asList("John"),
                    Arrays.asList("Elephant"),
                    Arrays.asList("First Aid"),
                    Collections.emptyList(),
                    "Available",
                    3
            );

            System.out.println("TEST 10 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 10 PASSED: Invalid team information rejected.");
        }

        // TEST 11: Invalid incident status
        try {

            manager.updateIncidentStatus(
                    "INC-0001",
                    "Unknown Status"
            );

            System.out.println("TEST 11 FAILED");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "TEST 11 PASSED: Invalid status rejected.");
        }

        System.out.println("------------------------------");
        System.out.println("EXCEPTION TESTS COMPLETED");
    }
}