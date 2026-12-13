package model;

import java.util.ArrayList;
import java.util.List;

public class RescueIncident {

    private String incidentId;
    private Animal animal;
    private String location;
    private boolean immediateDanger;
    private String description;
    private String reporterContact;
    private String environmentalRisk;

    private List<String> requiredSkills;
    private List<String> requiredEquipment;

    // Original six-parameter constructor
    public RescueIncident(
            String incidentId,
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact) {

        this(
                incidentId,
                animal,
                location,
                immediateDanger,
                description,
                reporterContact,
                "Low",
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    // Seven-parameter constructor
    public RescueIncident(
            String incidentId,
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            String environmentalRisk) {

        this(
                incidentId,
                animal,
                location,
                immediateDanger,
                description,
                reporterContact,
                environmentalRisk,
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    // Nine-parameter constructor
    public RescueIncident(
            String incidentId,
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            String environmentalRisk,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Incident ID cannot be empty");
        }

        if (animal == null) {
            throw new IllegalArgumentException("Animal details are required");
        }

        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location details are required");
        }

        if (reporterContact == null || reporterContact.trim().isEmpty()) {
            throw new IllegalArgumentException("Reporter contact is required");
        }

        if (environmentalRisk == null ||
                !(environmentalRisk.equalsIgnoreCase("High")
                        || environmentalRisk.equalsIgnoreCase("Medium")
                        || environmentalRisk.equalsIgnoreCase("Low"))) {

            throw new IllegalArgumentException(
                    "Environmental risk must be High, Medium or Low"
            );
        }

        if (requiredSkills == null) {
            throw new IllegalArgumentException("Required skills cannot be null");
        }

        if (requiredEquipment == null) {
            throw new IllegalArgumentException("Required equipment cannot be null");
        }

        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.immediateDanger = immediateDanger;
        this.description = description;
        this.reporterContact = reporterContact;
        this.environmentalRisk = environmentalRisk;

        // Defensive copying
        this.requiredSkills = new ArrayList<>(requiredSkills);
        this.requiredEquipment = new ArrayList<>(requiredEquipment);
    }

    // Getters

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public String getDescription() {
        return description;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public String getEnvironmentalRisk() {
        return environmentalRisk;
    }

    public List<String> getRequiredSkills() {
        return new ArrayList<>(requiredSkills);
    }

    public List<String> getRequiredEquipment() {
        return new ArrayList<>(requiredEquipment);
    }

    // Setters

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location details are required");
        }

        this.location = location;
    }

    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }

        this.description = description;
    }

    public void setReporterContact(String reporterContact) {
        if (reporterContact == null || reporterContact.trim().isEmpty()) {
            throw new IllegalArgumentException("Reporter contact is required");
        }

        this.reporterContact = reporterContact;
    }

    public void setEnvironmentalRisk(String environmentalRisk) {
        if (environmentalRisk == null ||
                !(environmentalRisk.equalsIgnoreCase("High")
                        || environmentalRisk.equalsIgnoreCase("Medium")
                        || environmentalRisk.equalsIgnoreCase("Low"))) {

            throw new IllegalArgumentException(
                    "Environmental risk must be High, Medium or Low"
            );
        }

        this.environmentalRisk = environmentalRisk;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        if (requiredSkills == null) {
            throw new IllegalArgumentException("Required skills cannot be null");
        }

        this.requiredSkills = new ArrayList<>(requiredSkills);
    }

    public void setRequiredEquipment(List<String> requiredEquipment) {
        if (requiredEquipment == null) {
            throw new IllegalArgumentException("Required equipment cannot be null");
        }

        this.requiredEquipment = new ArrayList<>(requiredEquipment);
    }
}