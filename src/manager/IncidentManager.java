package manager;

import model.Animal;
import model.RescueIncident;
import model.Rescueteam;
import service.PriorityCalculator;
import service.TeamMatcher;
import persistence.FileManager;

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
    private FileManager fileManager;

    // Constructor
    public IncidentManager(List<Rescueteam> teams) {

        if (teams == null) {
            throw new IllegalArgumentException("Teams cannot be null");
        }

        this.incidents = new ArrayList<>();
        this.teams = new ArrayList<>(teams);

        this.incidentPriorities = new HashMap<>();
        this.incidentStatuses = new HashMap<>();
        this.assignedTeams = new HashMap<>();

        this.priorityCalculator = new PriorityCalculator();
        this.teamMatcher = new TeamMatcher();

        this.incidentCounter = new AtomicInteger(1);
        this.fileManager = new FileManager();

        // Load previously saved statuses first
        fileManager.loadStatuses(incidentStatuses);

        // Load previously saved incidents
        loadExistingIncidents();
    }

    // Load previously saved incidents from CSV
    private synchronized void loadExistingIncidents() {

        List<RescueIncident> savedIncidents =
                fileManager.loadIncidents();

        int highestId = 0;

        for (RescueIncident incident : savedIncidents) {

            incidents.add(incident);

            String incidentId = incident.getIncidentId();

            // Calculate priority again
            String priority =
                    priorityCalculator.calculatePriority(incident);

            incidentPriorities.put(incidentId, priority);

            // Add default status only if no saved status exists
            incidentStatuses.putIfAbsent(
                    incidentId,
                    "Pending Assignment"
            );

            // Find the highest existing incident number
            try {

                if (incidentId == null ||
                        !incidentId.startsWith("INC-")) {

                    throw new IllegalArgumentException(
                            "Invalid incident ID"
                    );
                }

                int idNumber = Integer.parseInt(
                        incidentId.substring(4)
                );

                if (idNumber > highestId) {
                    highestId = idNumber;
                }

            } catch (IllegalArgumentException e) {

                System.err.println(
                        "Invalid incident ID: " + incidentId
                );
            }
        }

        // Continue numbering after the highest saved incident
        incidentCounter.set(highestId + 1);
    }

    // Register a new rescue incident
    public synchronized RescueIncident registerIncident(
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        // Generate unique incident ID
        String incidentId = String.format(
                "INC-%04d",
                incidentCounter.getAndIncrement()
        );

        // Create incident
        RescueIncident incident = new RescueIncident(
                incidentId,
                animal,
                location,
                immediateDanger,
                description,
                reporterContact
        );

        // Calculate priority
        String priority =
                priorityCalculator.calculatePriority(incident);

        // Find suitable rescue team
        Rescueteam team = teamMatcher.findSuitableTeam(
                incident,
                teams,
                requiredSkills,
                requiredEquipment
        );

        // Save incident to CSV
        fileManager.saveIncident(incident);

        // Store incident information
        incidents.add(incident);
        incidentPriorities.put(incidentId, priority);

        // Assign suitable team
        if (team != null) {

            assignedTeams.put(incidentId, team);
            incidentStatuses.put(incidentId, "Assigned");

        } else {

            incidentStatuses.put(incidentId, "Pending Assignment");
        }

        //save updated statuses
        fileManager.saveStatuses(incidentStatuses);

        return incident;
    }

    // Get all incidents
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
            String incidentId,
            String newStatus) {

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

        //save updated statuses
        fileManager.saveStatuses(incidentStatuses);
    }

    // Get pending incidents
    public synchronized List<RescueIncident> getPendingIncidents() {

        List<RescueIncident> pendingIncidents = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            String status = incidentStatuses.get(
                    incident.getIncidentId()
            );

            if ("Pending Assignment".equals(status)) {
                pendingIncidents.add(incident);
            }
        }

        return pendingIncidents;
    }

    // Generate pending incident report
    public synchronized void generatePendingReport(String outputFile) {

        fileManager.generatePendingReport(
                getPendingIncidents(),
                incidentStatuses,
                outputFile
        );
    }

    // Generate completed incident report
    public synchronized void generateCompletedReport(String outputFile) {

        List<RescueIncident> completedIncidents = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            String status = incidentStatuses.get(
                    incident.getIncidentId()
            );

            if ("Completed".equalsIgnoreCase(status)) {
                completedIncidents.add(incident);
            }
        }

        fileManager.generateCompletedReport(
                completedIncidents,
                incidentStatuses,
                outputFile
        );
    }
}