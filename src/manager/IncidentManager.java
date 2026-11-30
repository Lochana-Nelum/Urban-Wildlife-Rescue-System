package manager;

import model.Animal;
import model.RescueIncident;
import model.Rescueteam;
import service.PriorityCalculator;
import service.TeamMatcher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class IncidentManager {

    private List<RescueIncident> incidents;
    private List<Rescueteam> teams;

    private Map<String, String> incidentPriorities;
    private Map<String, String> incidentStatuses;
    private Map<String, Rescueteam> assignedTeams;

    private PriorityCalculator priorityCalculator;
    private TeamMatcher teamMatcher;

    private AtomicInteger incidentCounter;

    //Constructor
    public IncidentManager(List<Rescueteam> teams) {

        if (teams == null) {
            throw new IllegalArgumentException("teams cannot be null");
        }

        this.incidents = new ArrayList<>();
        this.teams = new ArrayList<>(teams);

        this.incidentPriorities = new HashMap<>();
        this.incidentStatuses = new HashMap<>();
        this.assignedTeams = new HashMap<>();

        this.priorityCalculator = new PriorityCalculator();
        this.teamMatcher = new TeamMatcher();

        this.incidentCounter = new AtomicInteger(1);
    }

    //Register a new rescue incident
    public synchronized RescueIncident registerIncident(
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        //Generate unique incident ID
        String incidentId = String.format(
                "INC-%04d", incidentCounter.getAndIncrement()
        );

        //Create incident
        RescueIncident incident = new RescueIncident(
                incidentId,
                animal,
                location,
                immediateDanger,
                description,
                reporterContact
        );

        //Calculate priority
        String priority = priorityCalculator.calculatePriority(incident);

        //Find suitable rescue team
        Rescueteam team =teamMatcher.findSuitableTeam(
                incident,
                teams,
                requiredSkills,
                requiredEquipment
        );

        //Store incident information
        incidents.add(incident);
        incidentPriorities.put(incidentId, priority);

        if (team != null) {
            assignedTeams.put(incidentId, team);
            incidentStatuses.put(incidentId, "Assigned");
        } else {
            incidentStatuses.put(incidentId, "Pending assigned");
        }

        return incident;
    }

    //Get all incidents
    public synchronized List<RescueIncident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    // Get incident priority
    public synchronized String getIncidentPriority(String incidentId) {
        return incidentPriorities.get(incidentId);
    }

    // Get incident status
    public synchronized String getIncidentStatus(String incidentId) {
        return incidentStatuses.get(incidentId);
    }

    // Get assigned rescue team
    public synchronized Rescueteam getAssignedTeam(String incidentId) {
        return assignedTeams.get(incidentId);
    }

    // Update incident status
    public synchronized void updateIncidentStatus(
            String incidentId, String newStatus) {

        if (!incidentStatuses.containsKey(incidentId)) {
            throw new IllegalArgumentException("Incident not found");
        }

        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }

        String currentStatus = incidentStatuses.get(incidentId);

        // Release team workload when incident is completed
        if (newStatus.equalsIgnoreCase("Completed")
                && !currentStatus.equalsIgnoreCase("Completed")) {

            Rescueteam team = assignedTeams.get(incidentId);

            if (team != null) {
                team.completeIncident();
            }
        }

        incidentStatuses.put(incidentId, newStatus);
    }

    // Get pending incidents
    public synchronized List<RescueIncident> getPendingIncidents() {

        List<RescueIncident> pendingIncidents = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            String status = incidentStatuses.get(
                    incident.getIncidentId());

            if ("Pending Assignment".equals(status)) {
                pendingIncidents.add(incident);
            }
        }

        return pendingIncidents;
    }
}
