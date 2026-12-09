package app;

import model.Animal;

public class AnimalTest {

    public static void main(String[] args) {

        System.out.println("ANIMAL CLASS TEST");
        System.out.println("----------------------------");

        // TEST 1: Create a valid animal
        System.out.println("\nTEST 1: Valid Animal");

        Animal animal = new Animal(
                "Elephant",
                "Injured",
                2,
                "First aid required"
        );

        System.out.println("Animal: " + animal.getAnimalType());
        System.out.println("Condition: " + animal.getCondition());
        System.out.println("Number: " + animal.getNumberOfAnimals());
        System.out.println("Requirements: " + animal.getSpecialRequirements());

        System.out.println("Valid animal test PASSED");


        // TEST 2: Test zero animal count
        System.out.println("\nTEST 2: Zero Animal Count");

        try {

            Animal invalidAnimal = new Animal(
                    "Elephant",
                    "Injured",
                    0,
                    "First aid required"
            );

            System.out.println("ERROR: Invalid animal was accepted.");

        } catch (IllegalArgumentException e) {

            System.out.println("Validation test PASSED");
            System.out.println("Error: " + e.getMessage());
        }


        // TEST 3: Test negative animal count
        System.out.println("\nTEST 3: Negative Animal Count");

        try {

            Animal invalidAnimal = new Animal(
                    "Elephant",
                    "Injured",
                    -2,
                    "First aid required"
            );

            System.out.println("ERROR: Invalid animal was accepted.");

        } catch (IllegalArgumentException e) {

            System.out.println("Validation test PASSED");
            System.out.println("Error: " + e.getMessage());
        }


        System.out.println("\nALL ANIMAL TESTS COMPLETED");
    }

}