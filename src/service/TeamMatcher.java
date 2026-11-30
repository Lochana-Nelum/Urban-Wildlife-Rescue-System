package service;

import model.RescueIncident;
import model.Rescueteam;
import model.Equipment;

import java.util.List;

public class TeamMatcher {

    //Find a suitable rescue tea,
    public Rescueteam findSuitableTeam(
            RescueIncident incident,
            List<Rescueteam> teams,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        if (incident == null || teams == null) {
            throw new IllegalArgumentException(
                    "Skills and Equipment lists cannot be null"
            );
        }

        String animalType = incident.getAnimal()
                .getAnimalType().trim();

        //Search through available teams
        for (Rescueteam team : teams) {

            if (!team.isAvailable()) {
                continue;
            }

            //check animal compatibility
            boolean animalCompatible = team.getAnimalCategories()
                    .stream()
                    .anyMatch(category ->
                            category.equalsIgnoreCase(animalType));

            if(!animalCompatible) {
                continue;
            }

            //check required skills
            boolean skillsAvailable = requiredSkills.stream()
                    .allMatch(requiredSkill ->
                            team.getSkills().stream()
                                    .anyMatch(skill ->
                                            skill.equalsIgnoreCase(requiredSkill)));

            if(!skillsAvailable) {
                continue;
            }

            //check required equipment
            boolean equipmentAvailable = requiredEquipment.stream()
                    .allMatch(requiredItem ->
                            team.getEquipment().stream()
                                    .anyMatch(item ->
                                        item.getEquipmentName()
                                                .equalsIgnoreCase(requiredItem)
                                                && item.isAvailable()
                                                && item.getQuantity() > 0));

            if(!equipmentAvailable) {
                continue;
            }

            // Assign incident to the suitable team
            team.assignIncident();

            return team;
        }

        //No suitable team found

        return null;
    }
}
