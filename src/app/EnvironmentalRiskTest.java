package app;

import model.Animal;
import model.RescueIncident;

public class EnvironmentalRiskTest {

    public static void main(String[] args) {

        System.out.println("ENVIRONMENTAL RISK TESTS");
        System.out.println("----------------------------");

        Animal animal = new Animal(
                "Elephant",
                "Injured",
                1,
                "First aid required"
        );

        // TEST 1: Accept High environmental risk
        try {
            RescueIncident incident = new RescueIncident(
                    "INC-001", animal, "Busy road",
                    false, "Elephant near road",
                    "0771234567", "High"
            );

            System.out.println(
                    "TEST 1 PASSED: High environmental risk accepted."
            );

        } catch (Exception e) {
            System.out.println("TEST 1 FAILED: " + e.getMessage());
        }

        // TEST 2: Accept Medium environmental risk
        try {
            RescueIncident incident = new RescueIncident(
                    "INC-002", animal, "Residential area",
                    false, "Displaced animal",
                    "0771234567", "Medium"
            );

            System.out.println(
                    "TEST 2 PASSED: Medium environmental risk accepted."
            );

        } catch (Exception e) {
            System.out.println("TEST 2 FAILED: " + e.getMessage());
        }

        // TEST 3: Accept Low environmental risk
        try {
            RescueIncident incident = new RescueIncident(
                    "INC-003", animal, "Safe garden",
                    false, "Animal needs assistance",
                    "0771234567", "Low"
            );

            System.out.println(
                    "TEST 3 PASSED: Low environmental risk accepted."
            );

        } catch (Exception e) {
            System.out.println("TEST 3 FAILED: " + e.getMessage());
        }

        // TEST 4: Reject invalid environmental risk
        try {
            new RescueIncident(
                    "INC-004", animal, "City",
                    false, "Animal needs assistance",
                    "0771234567", "Dangerous"
            );

            System.out.println(
                    "TEST 4 FAILED: Invalid environmental risk accepted."
            );

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "TEST 4 PASSED: Invalid environmental risk rejected."
            );
        }

        // TEST 5: Reject null environmental risk
        try {
            new RescueIncident(
                    "INC-005", animal, "City",
                    false, "Animal needs assistance",
                    "0771234567", null
            );

            System.out.println(
                    "TEST 5 FAILED: Null environmental risk accepted."
            );

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "TEST 5 PASSED: Null environmental risk rejected."
            );
        }

        // TEST 6: Test environmental risk setter
        try {
            RescueIncident incident = new RescueIncident(
                    "INC-006", animal, "Kurunegala",
                    false, "Animal needs assistance",
                    "0771234567", "Low"
            );

            incident.setEnvironmentalRisk("High");

            if (incident.getEnvironmentalRisk().equals("High")) {
                System.out.println(
                        "TEST 6 PASSED: Environmental risk setter works."
                );
            } else {
                System.out.println(
                        "TEST 6 FAILED: Environmental risk was not updated."
                );
            }

        } catch (Exception e) {
            System.out.println("TEST 6 FAILED: " + e.getMessage());
        }

        // TEST 7: Test original six-parameter constructor
        try {
            RescueIncident incident = new RescueIncident(
                    "INC-007", animal, "Kurunegala",
                    false, "Animal needs assistance",
                    "0771234567"
            );

            if (incident.getEnvironmentalRisk().equals("Low")) {
                System.out.println(
                        "TEST 7 PASSED: Original constructor uses Low risk by default."
                );
            } else {
                System.out.println(
                        "TEST 7 FAILED: Default environmental risk incorrect."
                );
            }

        } catch (Exception e) {
            System.out.println("TEST 7 FAILED: " + e.getMessage());
        }

        System.out.println("----------------------------");
        System.out.println("ENVIRONMENTAL RISK TESTS COMPLETED");
    }
}