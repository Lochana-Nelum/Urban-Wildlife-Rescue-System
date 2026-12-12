package app;

import model.Animal;
import model.RescueIncident;
import service.PriorityCalculator;

public class PriorityCalculatorTest {

    public static void main(String[] args) {

        PriorityCalculator calculator = new PriorityCalculator();

        System.out.println("PRIORITY CALCULATOR TESTS");
        System.out.println("----------------------------");

        // TEST 1: Critical due to immediate danger
        testPriority(calculator, "Elephant", "Injured", 1,
                true, "Low", "Critical", "Immediate danger");

        // TEST 2: Critical due to severe condition
        testPriority(calculator, "Deer", "Severe condition", 1,
                false, "Low", "Critical", "Severe condition");

        // TEST 3: High due to injury
        testPriority(calculator, "Monkey", "Injured", 1,
                false, "Low", "High", "Injured animal");

        // TEST 4: High due to trapped condition
        testPriority(calculator, "Dog", "Trapped", 1,
                false, "Low", "High", "Trapped animal");

        // TEST 5: High due to animal count
        testPriority(calculator, "Bird", "Healthy", 5,
                false, "Low", "High", "Five or more animals");

        // TEST 6: Medium due to sickness
        testPriority(calculator, "Cat", "Sick", 1,
                false, "Low", "Medium", "Sick animal");

        // TEST 7: Medium due to weakness
        testPriority(calculator, "Monkey", "Weak", 1,
                false, "Low", "Medium", "Weak animal");

        // TEST 8: Medium due to displacement
        testPriority(calculator, "Elephant", "Displaced", 1,
                false, "Low", "Medium", "Displaced animal");

        // TEST 9: Low priority
        testPriority(calculator, "Bird", "Healthy", 1,
                false, "Low", "Low", "Healthy animal");

        // TEST 10: Null incident
        try {
            calculator.calculatePriority(null);
            System.out.println("TEST 10 FAILED: Null incident accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 10 PASSED: Null incident rejected.");
        }

        // TEST 11: High environmental risk
        testPriority(calculator, "Elephant", "Healthy", 1,
                false, "High", "High", "High environmental risk");

        // TEST 12: Medium environmental risk
        testPriority(calculator, "Bird", "Healthy", 1,
                false, "Medium", "Medium", "Medium environmental risk");

        // TEST 13: Low environmental risk
        testPriority(calculator, "Bird", "Healthy", 1,
                false, "Low", "Low", "Low environmental risk");

        // TEST 14: Critical overrides high environmental risk
        testPriority(calculator, "Elephant", "Severe", 1,
                false, "High", "Critical", "Critical overrides environmental risk");

        // TEST 15: High environmental risk overrides medium condition
        testPriority(calculator, "Monkey", "Sick", 1,
                false, "High", "High", "High risk overrides medium condition");

        System.out.println("----------------------------");
        System.out.println("PRIORITY CALCULATOR TESTS COMPLETED");
    }

    // Reusable priority testing method
    private static void testPriority(
            PriorityCalculator calculator,
            String animalType,
            String condition,
            int numberOfAnimals,
            boolean immediateDanger,
            String environmentalRisk,
            String expectedPriority,
            String testDescription) {

        try {
            Animal animal = new Animal(
                    animalType,
                    condition,
                    numberOfAnimals,
                    "No special requirements"
            );

            RescueIncident incident = new RescueIncident(
                    "TEST-001",
                    animal,
                    "Kurunegala",
                    immediateDanger,
                    "Test rescue incident",
                    "0771234567",
                    environmentalRisk
            );

            String actualPriority = calculator.calculatePriority(incident);

            if (expectedPriority.equals(actualPriority)) {
                System.out.println("PASSED: " + testDescription);

            } else {
                System.out.println(
                        "FAILED: " + testDescription
                                + " | Expected: " + expectedPriority
                                + " | Actual: " + actualPriority
                );
            }

        } catch (Exception e) {
            System.out.println(
                    "FAILED: " + testDescription + " | " + e.getMessage()
            );
        }
    }
}