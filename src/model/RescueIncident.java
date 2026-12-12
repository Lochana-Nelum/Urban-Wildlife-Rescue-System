package model;

public class RescueIncident {

    private String incidentId;
    private Animal animal;
    private String location;
    private boolean immediateDanger;
    private String description;
    private String reporterContact;
    private String environmentalRisk;

    // Original constructor (six parameters)
    // Default environmental risk is Low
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
                "Low"
        );
    }

    // New constructor (seven parameters)
    public RescueIncident(
            String incidentId,
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            String environmentalRisk) {

        // Validate incident ID
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Incident ID cannot be empty");
        }

        // Validate animal details
        if (animal == null) {
            throw new IllegalArgumentException("Animal details are required");
        }

        // Validate location
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location details are required");
        }

        // Validate reporter contact
        if (reporterContact == null || reporterContact.trim().isEmpty()) {
            throw new IllegalArgumentException("Reporter contact is required");
        }

        // Validate environmental risk
        if (environmentalRisk == null ||
                !(environmentalRisk.equalsIgnoreCase("High")
                        || environmentalRisk.equalsIgnoreCase("Medium")
                        || environmentalRisk.equalsIgnoreCase("Low"))) {

            throw new IllegalArgumentException(
                    "Environmental risk must be High, Medium or Low"
            );
        }

        // Assign values to class attributes
        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.immediateDanger = immediateDanger;
        this.description = description;
        this.reporterContact = reporterContact;
        this.environmentalRisk = environmentalRisk;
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
}