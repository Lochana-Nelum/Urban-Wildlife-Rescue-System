package app;

import model.Animal;
import model.RescueIncident;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RescueIncidentTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== RESCUE INCIDENT TESTS =====");

        testIncidentCreation();
        testIncidentDetails();
        testEnvironmentalRisk();
        testRequiredSkills();
        testRequiredEquipment();
        testDefensiveCopying();

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        System.out.println("================================");
    }

    private static void check(String testName, boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }

    private static RescueIncident createIncident() {

        Animal animal = new Animal(
                "Elephant",
                "Injured",
                1,
                "Requires careful handling"
        );

        return new RescueIncident(
                "TEST-INC-001",
                animal,
                "Kurunegala",
                true,
                "Elephant injured near a road",
                "0771234567",
                "High",
                Arrays.asList("First Aid", "Animal Handling"),
                Arrays.asList("Transport Cage", "First Aid Kit")
        );
    }

    private static void testIncidentCreation() {

        RescueIncident incident = createIncident();

        check(
                "Incident created successfully",
                incident != null
        );
    }

    private static void testIncidentDetails() {

        RescueIncident incident = createIncident();

        check(
                "Incident ID is correct",
                incident.getIncidentId().equals("TEST-INC-001")
        );

        check(
                "Location is correct",
                incident.getLocation().equals("Kurunegala")
        );

        check(
                "Immediate danger is recorded",
                incident.isImmediateDanger()
        );

        check(
                "Reporter contact is recorded",
                incident.getReporterContact().equals("0771234567")
        );
    }

    private static void testEnvironmentalRisk() {

        RescueIncident incident = createIncident();

        check(
                "Environmental risk is recorded",
                incident.getEnvironmentalRisk().equals("High")
        );
    }

    private static void testRequiredSkills() {

        RescueIncident incident = createIncident();

        check(
                "Required skills are stored",
                incident.getRequiredSkills().contains("First Aid")
                        && incident.getRequiredSkills().contains("Animal Handling")
        );
    }

    private static void testRequiredEquipment() {

        RescueIncident incident = createIncident();

        check(
                "Required equipment is stored",
                incident.getRequiredEquipment().contains("Transport Cage")
                        && incident.getRequiredEquipment().contains("First Aid Kit")
        );
    }

    private static void testDefensiveCopying() {

        List<String> skills = new ArrayList<>(
                Arrays.asList("First Aid")
        );

        List<String> equipment = new ArrayList<>(
                Arrays.asList("Transport Cage")
        );

        Animal animal = new Animal(
                "Elephant",
                "Injured",
                1,
                "Requires careful handling"
        );

        RescueIncident incident = new RescueIncident(
                "TEST-INC-002",
                animal,
                "Kurunegala",
                false,
                "Animal rescue report",
                "0771234567",
                "Medium",
                skills,
                equipment
        );

        // Change the original lists after creating the incident.
        skills.add("Climbing");
        equipment.add("Rope");

        check(
                "Required skills use defensive copying",
                !incident.getRequiredSkills().contains("Climbing")
        );

        check(
                "Required equipment uses defensive copying",
                !incident.getRequiredEquipment().contains("Rope")
        );
    }
}