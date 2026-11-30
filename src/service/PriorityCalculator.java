package service;

import model.RescueIncident;
import model.Animal;

public class PriorityCalculator {

    public String calculatePriority(RescueIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException("incident is null");
        }

        Animal animal = incident.getAnimal();

        String condition = animal.getCondition().toLowerCase();
        int numberOfAnimals = animal.getNumberOfAnimals();

        //Critical priority
        if (incident.isImmediateDanger()
            || condition.contains("critical")
            || condition.contains("severe")) {

            return "critical";
        }

        //High priority

        if (condition.contains("injured")
            || condition.contains("trapped")
            || numberOfAnimals >= 5) {

            return "High";
        }

        //Medium priority
        if (condition.contains("sick")
            || condition.contains("weal")
            || condition.contains("displaced")) {

            return "Medium";
        }

        //Low priority
        return "Low";
    }
}
