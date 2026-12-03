package manager;

import model.Animal;
import model.RescueIncident;
import model.Rescueteam;

import java.util.List;

public class RescueCoordinator {

    private IncidentManager incidentManager;

    //Constructor
    public RescueCoordinator(List<Rescueteam>teams) {
        this.incidentManager = new IncidentManager(teams);
    }

    //Report a new animal rescur incident
    public RescueIncident reportIncident(
            String animalType,
            String condition,
            int numberOfAnimals,
            String specialRequirments,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            List<String> requiredSkills,
            List<String> requiredEquipment
    )
    {
        //Create animall object
        Animal animal = new Animal(
                animalType,
                condition,
                numberOfAnimals,
                specialRequirments
        );

        //Register incident
        return incidentManager.registerIncident(
                animal,
                location,
                immediateDanger,
                description,
                reporterContact,
                requiredSkills,
                requiredEquipment
        );
    }

    //Restrieve all incidents
    public List<RescueIncident> getAllIncidents() {
        return incidentManager.getAllIncidents();
    }

    //Retrive pending incidents
    public List<RescueIncident> getPendingIncidents(){
        return incidentManager.getPendingIncidents();
    }

    //Get incident priority
    public String getIncidentPriority(String incidentId){
        return incidentManager.getIncidentPriority(incidentId);
    }

    //Get incident status
    public String getIncidentStatus(String incidentId){
        return incidentManager.getIncidentStatus(incidentId);
    }

    //Get assigned team
    public Rescueteam getAssignedTeam(String incidentId){
        return incidentManager.getAssignedTeam(incidentId);
    }

    //Update incident status
    public void updateIncidentStatus (String incidentId, String status){
        incidentManager.updateIncidentStatus(incidentId, status);
    }

    // Generate pending incident report
    public void generatePendingReport(String outputFile) {
        incidentManager.generatePendingReport(outputFile);
    }

    // Generate completed incident report
    public void generateCompletedReport(String outputFile) {
        incidentManager.generateCompletedReport(outputFile);
    }
}
