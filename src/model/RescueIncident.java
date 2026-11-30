package model;

public class RescueIncident {

    private String incidentId;
    private Animal animal;
    private String location;
    private boolean immediateDanger;
    private String description;
    private String reporterContact;

    public RescueIncident(String incidentId, Animal animal, String location, boolean immediateDanger, String description, String reporterContact) {

        //validate  incident ID
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException("incidentId cannot be empty");
        }

        //validate animal details
        if (animal == null) {
            throw new IllegalArgumentException("animal details are Required");
        }

        //validate location
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("location details are Required");
        }

        //validate reporter contact
        if (reporterContact == null || reporterContact.trim().isEmpty()) {
            throw new IllegalArgumentException("reporterContact details are Required");
        }

        //Assign values to class attributes
        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.immediateDanger = immediateDanger;
        this.description = description;
        this.reporterContact = reporterContact;

    }

    //Getters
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

    //Setters
    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("location details are Required");
        }
        this.location = location;
    }

    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("description details are Required");
        }
    }

    public void setReporterContact(String reporterContact) {
        if (reporterContact == null || reporterContact.trim().isEmpty()) {
            throw new IllegalArgumentException("reporterContact details are Required");
        }
        this.reporterContact = reporterContact;
    }

}
