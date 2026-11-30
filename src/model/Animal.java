package model;

public class Animal {

    private String animalType;
    private String condition;
    private int numberOfAnimals;
    private String specialRequirments;

    public Animal(String animalType, String condition, int numberOfAnimals, String specialRequirements) {
        if (numberOfAnimals <= 0) {
            throw new IllegalArgumentException("Invalid number of animals entered");
        }

        this.animalType = animalType;
        this.condition = condition;
        this.numberOfAnimals = numberOfAnimals;
        this.specialRequirments = specialRequirements;

    }

    public String getAnimalType() {
        return animalType;
    }

    public String getCondition() {
        return condition;
    }

    public int getNumberOfAnimals() {
        return numberOfAnimals;
    }

    public String getSpecialRequirements() {
        return specialRequirments;
    }

    public void setAnimalType(String animalType) {
        this.animalType = animalType;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public void setNumberOfAnimals(int numberOfAnimals) {
        if (numberOfAnimals <= 0) {
            throw new IllegalArgumentException("Invalid number of animals entered");
        }

        this.numberOfAnimals = numberOfAnimals;
    }
    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirments = specialRequirements;
    }


}

