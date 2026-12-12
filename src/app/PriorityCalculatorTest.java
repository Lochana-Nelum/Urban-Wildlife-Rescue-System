package app;

import model.Animal;
import model.RescueIncident;
import service.PriorityCalculator;

public class PriorityCalculatorTest {

    public static void main(String[] args) {

        PriorityCalculator calculator = new PriorityCalculator();

        System.out.println("PRIORITY CALCULATOR TESTS");
        System.out.println("----------------------------");

        // TEST 1: Critical priority due to immediate danger
        testPriority(
                calculator,
                "Elephant", "Injured", 1, true,
                "Critical", "Immediate danger"
        );

        // TEST 2: Critical priority due to severe condition
        testPriority(
                calculator,
                "Deer", "Severe condition", 1, false,
                "Critical", "Severe condition"
        );

        // TEST 3: High priority due to injury
        testPriority(
                calculator,
                "Monkey", "Injured", 1, false,
                "High", "Injured animal"
        );

        // TEST 4: High priority due to trapped condition
        testPriority(
                calculator,
                "Dog", "Trapped", 1, false,
                "High", "Trapped animal"
        );

        // TEST 5: High priority due to animal count
        testPriority(
                calculator,
                "Bird", "Healthy", 5, false,
                "High", "Five or more animals"
        );

        // TEST 6: Medium priority due to sickness
        testPriority(
                calculator,
                "Cat", "Sick", 1, false,
                "Medium", "Sick animal"
        );

        // TEST 7: Medium priority due to weakness
        testPriority(
                calculator,
                "Monkey", "Weak", 1, false,
                "Medium", "Weak animal"
        );

        // TEST 8: Medium priority due to displacement
        testPriority(
                calculator,
                "Elephant", "Displaced", 1, false,
                "Medium", "Displaced animal"
        );

        // TEST 9: Low priority for other conditions
        testPriority(
                calculator,
                "Bird", "Healthy", 1, false,
                "Low", "Healthy animal"
        );

        // TEST 10: Reject null incident
        try {
            calculator.calculatePriority(null);

            System.out.println("TEST 10 FAILED: Null incident accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 10 PASSED: Null incident rejected.");
        }

        System.out.println("----------------------------");
        System.out.println("PRIORITY CALCULATOR TESTS COMPLETED");
    }

    // Reusable method to test priority results
    private static void testPriority(
            PriorityCalculator calculator,
            String animalType,
            String condition,
            int numberOfAnimals,
            boolean immediateDanger,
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
                    "0771234567"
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