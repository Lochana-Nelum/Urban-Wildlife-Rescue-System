package service;

import model.Rescueteam;
import model.RescueIncident;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TeamMatcher {

    /**
     * Finds and ranks all suitable rescue teams for an incident.
     *
     * Matching criteria:
     * 1. Animal type compatibility
     * 2. Required rescue skills
     * 3. Required equipment
     * 4. Team availability
     * 5. Current workload
     *
     * IMPORTANT:
     * This method only recommends teams.
     * It does not assign incidents or change team workloads.
     *
     * @return Ranked list of suitable teams.
     */
    public List<Rescueteam> findSuitableTeams(
            RescueIncident incident,
            List<Rescueteam> teams,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        // Validate input parameters
        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident cannot be null"
            );
        }

        if (incident.getAnimal() == null) {
            throw new IllegalArgumentException(
                    "Animal details are required"
            );
        }

        if (teams == null) {
            throw new IllegalArgumentException(
                    "Team list cannot be null"
            );
        }

        if (requiredSkills == null || requiredEquipment == null) {
            throw new IllegalArgumentException(
                    "Required skills and equipment lists cannot be null"
            );
        }

        String animalType = incident.getAnimal()
                .getAnimalType().trim();

        List<Rescueteam> suitableTeams = new ArrayList<>();

        // Search through all rescue teams
        for (Rescueteam team : teams) {

            if (team == null || !team.isAvailable()) {
                continue;
            }

            // Check animal compatibility
            boolean animalCompatible = team.getAnimalCategories()
                    .stream()
                    .anyMatch(category ->
                            category != null &&
                                    category.equalsIgnoreCase(animalType)
                    );

            if (!animalCompatible) {
                continue;
            }

            // Check required rescue skills
            boolean skillsAvailable = requiredSkills.stream()
                    .allMatch(requiredSkill ->
                            requiredSkill != null &&
                                    !requiredSkill.trim().isEmpty() &&
                                    team.getSkills().stream()
                                            .anyMatch(skill ->
                                                    skill != null &&
                                                            skill.equalsIgnoreCase(
                                                                    requiredSkill.trim()
                                                            )
                                            )
                    );

            if (!skillsAvailable) {
                continue;
            }

            // Check required equipment
            boolean equipmentAvailable = requiredEquipment.stream()
                    .allMatch(requiredItem ->
                            requiredItem != null &&
                                    !requiredItem.trim().isEmpty() &&
                                    team.getEquipment().stream()
                                            .anyMatch(item ->
                                                    item != null &&
                                                            item.getEquipmentName()
                                                                    .equalsIgnoreCase(
                                                                            requiredItem.trim()
                                                                    ) &&
                                                            item.isAvailable() &&
                                                            item.getQuantity() > 0
                                            )
                    );

            if (!equipmentAvailable) {
                continue;
            }

            // Add team to suitable teams list
            suitableTeams.add(team);
        }

        // Rank teams by current workload (lowest workload first)
        suitableTeams.sort(
                Comparator.comparingInt(
                        Rescueteam::getCurrentWorkload
                )
        );

        return suitableTeams;
    }

    /**
     * Finds the single most suitable rescue team.
     *
     * This method does not assign the incident.
     *
     * @return Best suitable team, or null if none is available.
     */
    public Rescueteam findSuitableTeam(
            RescueIncident incident,
            List<Rescueteam> teams,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        List<Rescueteam> suitableTeams = findSuitableTeams(
                incident,
                teams,
                requiredSkills,
                requiredEquipment
        );

        if (suitableTeams.isEmpty()) {
            return null;
        }

        return suitableTeams.get(0);
    }
}