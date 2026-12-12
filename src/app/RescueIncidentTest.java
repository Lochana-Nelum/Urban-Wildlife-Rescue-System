package app;

import model.Animal;
import model.RescueIncident;

public class RescueIncidentTest {

    public static void main(String[] args) {

        System.out.println("RESCUE INCIDENT TESTS");
        System.out.println("----------------------------");

        // TEST 1: Create a valid incident
        try {
            Animal animal = new Animal(
                    "Elephant",
                    "Injured",
                    1,
                    "First aid required"
            );

            RescueIncident incident = new RescueIncident(
                    "INC-0001",
                    animal,
                    "Kurunegala",
                    true,
                    "Elephant injured near the road",
                    "0771234567"
            );

            System.out.println("TEST 1 PASSED: Valid incident created.");

        } catch (Exception e) {
            System.out.println("TEST 1 FAILED: " + e.getMessage());
        }

        // TEST 2: Empty incident ID
        try {
            Animal animal = new Animal(
                    "Deer", "Injured", 1, "None"
            );

            new RescueIncident(
                    "",
                    animal,
                    "Kurunegala",
                    false,
                    "Injured deer",
                    "0771234567"
            );

            System.out.println("TEST 2 FAILED: Empty ID was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 2 PASSED: Empty ID rejected.");
        }

        // TEST 3: Null animal
        try {
            new RescueIncident(
                    "INC-0002",
                    null,
                    "Kurunegala",
                    false,
                    "Animal needs help",
                    "0771234567"
            );

            System.out.println("TEST 3 FAILED: Null animal was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 3 PASSED: Null animal rejected.");
        }

        // TEST 4: Empty location
        try {
            Animal animal = new Animal(
                    "Monkey", "Injured", 1, "None"
            );

            new RescueIncident(
                    "INC-0003",
                    animal,
                    "",
                    false,
                    "Injured monkey",
                    "0771234567"
            );

            System.out.println("TEST 4 FAILED: Empty location was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 4 PASSED: Empty location rejected.");
        }

        // TEST 5: Empty reporter contact
        try {
            Animal animal = new Animal(
                    "Bird", "Injured", 1, "None"
            );

            new RescueIncident(
                    "INC-0004",
                    animal,
                    "Kurunegala",
                    false,
                    "Injured bird",
                    ""
            );

            System.out.println("TEST 5 FAILED: Empty contact was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 5 PASSED: Empty contact rejected.");
        }

        // TEST 6: Test setter methods
        try {
            Animal animal = new Animal(
                    "Elephant", "Injured", 1, "First aid"
            );

            RescueIncident incident = new RescueIncident(
                    "INC-0005",
                    animal,
                    "Kurunegala",
                    false,
                    "Injured elephant",
                    "0771234567"
            );

            incident.setLocation("Colombo");
            incident.setDescription("Elephant rescued safely");
            incident.setReporterContact("0712345678");

            if (incident.getLocation().equals("Colombo")
                    && incident.getDescription().equals("Elephant rescued safely")
                    && incident.getReporterContact().equals("0712345678")) {

                System.out.println("TEST 6 PASSED: Setters updated values.");

            } else {
                System.out.println("TEST 6 FAILED: Setter values incorrect.");
            }

        } catch (Exception e) {
            System.out.println("TEST 6 FAILED: " + e.getMessage());
        }

        System.out.println("----------------------------");
        System.out.println("RESCUE INCIDENT TESTS COMPLETED");
    }
}
