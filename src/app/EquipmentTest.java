package app;

import model.Equipment;

public class EquipmentTest {

    public static void main(String[] args) {

        System.out.println("EQUIPMENT TESTS");
        System.out.println("----------------------------");

        // TEST 1: Create valid equipment
        try {
            Equipment equipment = new Equipment(
                    "EQ-001",
                    "First Aid Kit",
                    "Emergency medical supplies",
                    5,
                    true
            );

            System.out.println("TEST 1 PASSED: Valid equipment created.");

        } catch (Exception e) {
            System.out.println("TEST 1 FAILED: " + e.getMessage());
        }

        // TEST 2: Reject empty equipment ID
        try {
            new Equipment("", "First Aid Kit", "Medical supplies", 5, true);

            System.out.println("TEST 2 FAILED: Empty equipment ID accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 2 PASSED: Empty equipment ID rejected.");
        }

        // TEST 3: Reject empty equipment name
        try {
            new Equipment("EQ-002", "", "Medical supplies", 5, true);

            System.out.println("TEST 3 FAILED: Empty equipment name accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 3 PASSED: Empty equipment name rejected.");
        }

        // TEST 4: Reject negative quantity
        try {
            new Equipment("EQ-003", "First Aid Kit", "Medical supplies", -2, true);

            System.out.println("TEST 4 FAILED: Negative quantity accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 4 PASSED: Negative quantity rejected.");
        }

        // TEST 5: Allow zero quantity
        try {
            Equipment equipment = new Equipment(
                    "EQ-004",
                    "Rescue Rope",
                    "Heavy-duty rope",
                    0,
                    false
            );

            System.out.println("TEST 5 PASSED: Zero quantity accepted.");

        } catch (Exception e) {
            System.out.println("TEST 5 FAILED: " + e.getMessage());
        }

        // TEST 6: Test setter methods
        try {
            Equipment equipment = new Equipment(
                    "EQ-005",
                    "Rescue Gloves",
                    "Protective gloves",
                    10,
                    true
            );

            equipment.setQuantity(8);
            equipment.setDescription("Heavy-duty protective gloves");
            equipment.setAvailable(false);

            if (equipment.getQuantity() == 8
                    && equipment.getDescription().equals("Heavy-duty protective gloves")
                    && !equipment.isAvailable()) {

                System.out.println("TEST 6 PASSED: Setters updated values.");

            } else {
                System.out.println("TEST 6 FAILED: Setter values incorrect.");
            }

        } catch (Exception e) {
            System.out.println("TEST 6 FAILED: " + e.getMessage());
        }

        // TEST 7: Reject negative quantity through setter
        try {
            Equipment equipment = new Equipment(
                    "EQ-006",
                    "Rescue Rope",
                    "Heavy-duty rope",
                    5,
                    true
            );

            equipment.setQuantity(-3);

            System.out.println("TEST 7 FAILED: Negative quantity accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST 7 PASSED: Negative quantity rejected by setter.");
        }

        System.out.println("----------------------------");
        System.out.println("EQUIPMENT TESTS COMPLETED");
    }

}
