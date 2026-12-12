package model;

import java.util.ArrayList;
import java.util.List;

public class Rescueteam {

    private String teamId;
    private String teamName;
    private List<String> teamMembers;
    private List<String> animalCategories;
    private List<String> skills;
    private List<Equipment> equipment;
    private String status;
    private int maxSimultaneousIncidents;
    private int currentWorkload;

    // Constructor
    public Rescueteam(String teamId, String teamName,
                      List<String> teamMembers,
                      List<String> animalCategories,
                      List<String> skills,
                      List<Equipment> equipment,
                      String status,
                      int maxSimultaneousIncidents) {

        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException("Team ID cannot be empty");
        }

        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException("Team Name cannot be empty");
        }

        if (maxSimultaneousIncidents <= 0) {
            throw new IllegalArgumentException(
                    "Max Simultaneous Incidents cannot be zero or negative");
        }

        if (teamMembers == null || teamMembers.isEmpty()) {
            throw new IllegalArgumentException("Team Members cannot be empty");
        }

        if (animalCategories == null || animalCategories.isEmpty()) {
            throw new IllegalArgumentException("Animal Categories cannot be empty");
        }

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Team Status is required");
        }

        this.teamId = teamId;
        this.teamName = teamName;
        this.teamMembers = new ArrayList<>(teamMembers);
        this.animalCategories = new ArrayList<>(animalCategories);
        this.skills = skills == null ? new ArrayList<>() : new ArrayList<>(skills);
        this.equipment = equipment == null ? new ArrayList<>() : new ArrayList<>(equipment);
        this.status = status;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        this.currentWorkload = 0;
    }

    // Getters
    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public List<String> getTeamMembers() {
        return new ArrayList<>(teamMembers);
    }

    public List<String> getAnimalCategories() {
        return new ArrayList<>(animalCategories);
    }

    public List<String> getSkills() {
        return new ArrayList<>(skills);
    }

    public List<Equipment> getEquipment() {
        return new ArrayList<>(equipment);
    }

    public String getStatus() {
        return status;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    // Setters
    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        this.status = status;
    }

    public void setCurrentWorkload(int currentWorkload) {
        if (currentWorkload < 0 ||
                currentWorkload > maxSimultaneousIncidents) {
            throw new IllegalArgumentException(
                    "Current workload must be between 0 and maximum simultaneous incidents");
        }

        this.currentWorkload = currentWorkload;
    }

    // Check team availability
    public boolean isAvailable() {
        return status.equalsIgnoreCase("Available")
                && currentWorkload < maxSimultaneousIncidents;
    }

    // Add an incident to the team's workload
    public void assignIncident() {
        if (!isAvailable()) {
            throw new IllegalStateException("Team is not available");
        }

        currentWorkload++;
    }

    // Complete an incident
    public void completeIncident() {
        if (currentWorkload <= 0) {
            throw new IllegalStateException("No active incidents to complete");
        }

        currentWorkload--;
    }
}
