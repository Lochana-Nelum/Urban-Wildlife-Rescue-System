package service;

import model.RescueIncident;
import model.Animal;

import java.util.Locale;

public class PriorityCalculator {

    public String calculatePriority(RescueIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null");
        }

        Animal animal = incident.getAnimal();

        if (animal == null) {
            throw new IllegalArgumentException("Animal details are required");
        }

        String condition = animal.getCondition();

        if (condition == null || condition.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal condition is required");
        }

        condition = condition.toLowerCase(Locale.ROOT);

        int numberOfAnimals = animal.getNumberOfAnimals();

        // Critical priority
        if (incident.isImmediateDanger()
                || condition.contains("critical")
                || condition.contains("severe")) {

            return "Critical";
        }

        // High priority
        if (condition.contains("injured")
                || condition.contains("trapped")
                || numberOfAnimals >= 5) {

            return "High";
        }

        // Medium priority
        if (condition.contains("sick")
                || condition.contains("weak")
                || condition.contains("displaced")) {

            return "Medium";
        }

        // Low priority
        return "Low";
    }
}