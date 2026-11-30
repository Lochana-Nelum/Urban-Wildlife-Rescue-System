package app;

import model.Animal;

public class AnimalTest {

    public static void main(String[] args) {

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

    }
}