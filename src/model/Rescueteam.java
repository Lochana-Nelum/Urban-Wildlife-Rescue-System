package model;

import java.util.ArrayList;
import java.util.List;

public class Rescueteam {

    private final String teamId;
    private String teamName;
    private List<String> teamMembers;
    private List<String> animalCategories;
    private List<String> skills;
    private List<Equipment> equipment;

    private String status;
    private final int maxSimultaneousIncidents;
    private int currentWorkload;

    // Constructor
    public Rescueteam(
            String teamId,
            String teamName,
            List<String> teamMembers,
            List<String> animalCategories,
            List<String> skills,
            List<Equipment> equipment,
            String status,
            int maxSimultaneousIncidents) {

        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Team ID cannot be empty");
        }

        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Team Name cannot be empty");
        }

        if (teamMembers == null || teamMembers.isEmpty()) {
            throw new IllegalArgumentException(
                    "Team Members cannot be empty");
        }

        if (animalCategories == null || animalCategories.isEmpty()) {
            throw new IllegalArgumentException(
                    "Animal Categories cannot be empty");
        }

        if (maxSimultaneousIncidents <= 0) {
            throw new IllegalArgumentException(
                    "Maximum simultaneous incidents must be positive");
        }

        validateStatus(status);

        this.teamId = teamId.trim();
        this.teamName = teamName.trim();

        this.teamMembers = new ArrayList<>(teamMembers);
        this.animalCategories = new ArrayList<>(animalCategories);

        this.skills = skills == null
                ? new ArrayList<>()
                : new ArrayList<>(skills);

        this.equipment = equipment == null
                ? new ArrayList<>()
                : new ArrayList<>(equipment);

        this.status = status.trim();
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;

        this.currentWorkload = 0;
    }

    // Validate permitted team statuses
    private void validateStatus(String status) {

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Team Status is required");
        }

        boolean validStatus =
                status.equalsIgnoreCase("Available")
                        || status.equalsIgnoreCase("Assigned")
                        || status.equalsIgnoreCase("Unavailable");

        if (!validStatus) {
            throw new IllegalArgumentException(
                    "Invalid team status. Use Available, Assigned or Unavailable");
        }
    }

    // Getters

    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public synchronized List<String> getTeamMembers() {
        return new ArrayList<>(teamMembers);
    }

    public synchronized List<String> getAnimalCategories() {
        return new ArrayList<>(animalCategories);
    }

    public synchronized List<String> getSkills() {
        return new ArrayList<>(skills);
    }

    public synchronized List<Equipment> getEquipment() {
        return new ArrayList<>(equipment);
    }

    public synchronized String getStatus() {
        return status;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public synchronized int getCurrentWorkload() {
        return currentWorkload;
    }

    // Setters

    public synchronized void setStatus(String status) {

        validateStatus(status);

        // Prevent manually marking an active team as Available
        // while it still has assigned incidents.
        if (status.equalsIgnoreCase("Available")
                && currentWorkload > 0) {

            throw new IllegalStateException(
                    "Team cannot be marked Available while incidents are assigned");
        }

        this.status = status.trim();
    }

    public synchronized void setCurrentWorkload(int currentWorkload) {

        if (currentWorkload < 0
                || currentWorkload > maxSimultaneousIncidents) {

            throw new IllegalArgumentException(
                    "Workload must be between 0 and maximum capacity");
        }

        this.currentWorkload = currentWorkload;

        // Synchronise team status with workload
        if (currentWorkload > 0
                && !status.equalsIgnoreCase("Unavailable")) {

            status = "Assigned";

        } else if (currentWorkload == 0
                && status.equalsIgnoreCase("Assigned")) {

            status = "Available";
        }
    }

    // Check whether the team can accept another incident
    public synchronized boolean isAvailable() {

        return (status.equalsIgnoreCase("Available")
                || status.equalsIgnoreCase("Assigned"))
                && currentWorkload < maxSimultaneousIncidents;
    }

    // Assign an incident to the team
    public synchronized void assignIncident() {

        if (!isAvailable()) {
            throw new IllegalStateException(
                    "Team is unavailable or has reached maximum workload");
        }

        currentWorkload++;

        status = "Assigned";
    }

    // Complete an incident
    public synchronized void completeIncident() {

        if (currentWorkload <= 0) {
            throw new IllegalStateException(
                    "No active incidents to complete");
        }

        currentWorkload--;

        if (currentWorkload == 0) {
            status = "Available";
        } else {
            status = "Assigned";
        }
    }
}