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

        String environmentalRisk = incident.getEnvironmentalRisk();

        if (environmentalRisk == null) {
            throw new IllegalArgumentException("Environmental risk is required");
        }

        environmentalRisk = environmentalRisk.toLowerCase(Locale.ROOT);

        int numberOfAnimals = animal.getNumberOfAnimals();

        // CRITICAL PRIORITY
        if (incident.isImmediateDanger()
                || condition.contains("critical")
                || condition.contains("severe")) {

            return "Critical";
        }

        // HIGH PRIORITY
        if (environmentalRisk.equals("high")
                || condition.contains("injured")
                || condition.contains("trapped")
                || numberOfAnimals >= 5) {

            return "High";
        }

        // MEDIUM PRIORITY
        if (environmentalRisk.equals("medium")
                || condition.contains("sick")
                || condition.contains("weak")
                || condition.contains("displaced")) {

            return "Medium";
        }

        // LOW PRIORITY
        return "Low";
    }
}