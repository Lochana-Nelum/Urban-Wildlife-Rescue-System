package manager;

import model.Animal;
import model.Rescueteam;
import service.PriorityCalculator;
import service.TeamMatcher;
import persistence.FileManager;
import report.AbstractReport;
import report.PendingReport;
import report.CompletedReport;
import model.RescueIncident;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class IncidentManager {

    private final List<RescueIncident> incidents;
    private final List<Rescueteam> teams;

    private final Map<String, String> incidentPriorities;
    private final Map<String, String> incidentStatuses;
    private final Map<String, Rescueteam> assignedTeams;

    private final PriorityCalculator priorityCalculator;
    private final TeamMatcher teamMatcher;
    private final AtomicInteger incidentCounter;
    private final FileManager fileManager;
    private final AbstractReport pendingReport;
    private final AbstractReport completedReport;

    // Constructor
    public IncidentManager(List<Rescueteam> initialTeams) {

        if (initialTeams == null) {
            throw new IllegalArgumentException(
                    "Teams cannot be null");
        }

        incidents = new ArrayList<>();
        teams = new ArrayList<>();

        incidentPriorities = new HashMap<>();
        incidentStatuses = new HashMap<>();
        assignedTeams = new HashMap<>();

        priorityCalculator = new PriorityCalculator();
        teamMatcher = new TeamMatcher();

        incidentCounter = new AtomicInteger(1);
        fileManager = new FileManager();
        pendingReport = new PendingReport();
        completedReport = new CompletedReport();

        // Load previously saved teams
        List<Rescueteam> savedTeams = fileManager.loadTeams();

        if (!savedTeams.isEmpty()) {
            teams.addAll(savedTeams);
        } else {
            teams.addAll(initialTeams);
            fileManager.saveTeams(teams);
        }

        // Reset workloads before restoring active assignments
        for (Rescueteam team : teams) {
            team.setCurrentWorkload(0);
        }

        // Load statuses
        fileManager.loadStatuses(incidentStatuses);

        // Load assignments
        Map<String, String> savedAssignments = new HashMap<>();
        fileManager.loadAssignments(savedAssignments);

        // Load existing incidents and restore assignments
        loadExistingIncidents(savedAssignments);
    }

    // =====================================================
    // DATA RESTORATION
    // =====================================================

    private synchronized void loadExistingIncidents(
            Map<String, String> savedAssignments) {

        List<RescueIncident> savedIncidents =
                fileManager.loadIncidents();

        int highestId = 0;

        Set<String> validIncidentIds = new HashSet<>();

        for (RescueIncident incident : savedIncidents) {

            if (incident == null) {
                continue;
            }

            String incidentId = incident.getIncidentId();

            if (incidentId == null
                    || incidentId.trim().isEmpty()
                    || !validIncidentIds.add(incidentId)) {

                System.err.println(
                        "Skipping invalid or duplicate incident ID");

                continue;
            }

            try {

                if (!incidentId.startsWith("INC-")) {
                    throw new IllegalArgumentException(
                            "Invalid incident ID");
                }

                int idNumber = Integer.parseInt(
                        incidentId.substring(4));

                highestId = Math.max(highestId, idNumber);

            } catch (IllegalArgumentException e) {

                System.err.println(
                        "Invalid incident ID: " + incidentId);

                validIncidentIds.remove(incidentId);
                continue;
            }

            // Calculate priority
            String priority =
                    priorityCalculator.calculatePriority(incident);

            incidents.add(incident);

            incidentPriorities.put(incidentId, priority);

            // Restore status
            incidentStatuses.putIfAbsent(
                    incidentId,
                    "Pending Assignment");
        }

        // Continue numbering from the highest saved ID
        incidentCounter.set(highestId + 1);

        // Restore active assignments
        restoreAssignments(savedAssignments, validIncidentIds);

        // Save restored information
        fileManager.saveTeams(teams);
        fileManager.saveStatuses(incidentStatuses);
        saveAssignmentRecords();
    }

    private void restoreAssignments(
            Map<String, String> savedAssignments,
            Set<String> validIncidentIds) {

        for (Map.Entry<String, String> entry :
                savedAssignments.entrySet()) {

            String incidentId = entry.getKey();
            String teamId = entry.getValue();

            if (!validIncidentIds.contains(incidentId)) {
                continue;
            }

            String status = incidentStatuses.get(incidentId);

            // Completed and pending incidents do not consume workload
            if (status == null
                    || status.equalsIgnoreCase("Completed")
                    || status.equalsIgnoreCase("Pending Assignment")) {

                continue;
            }

            Rescueteam matchedTeam = findTeamById(teamId);

            if (matchedTeam == null) {

                System.err.println(
                        "Saved team not found: " + teamId);

                incidentStatuses.put(
                        incidentId,
                        "Pending Assignment");

                continue;
            }

            try {

                matchedTeam.assignIncident();

                assignedTeams.put(incidentId, matchedTeam);

            } catch (IllegalStateException e) {

                System.err.println(
                        "Unable to restore assignment for "
                                + incidentId);

                incidentStatuses.put(
                        incidentId,
                        "Pending Assignment");
            }
        }
    }

    // =====================================================
    // INCIDENT REGISTRATION
    // =====================================================

    // Register incident with default environmental risk
    public RescueIncident registerIncident(
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        return registerIncident(
                animal,
                location,
                immediateDanger,
                description,
                reporterContact,
                "Low",
                requiredSkills,
                requiredEquipment);
    }

    // Register incident with environmental risk
    public RescueIncident registerIncident(
            Animal animal,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            String environmentalRisk,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        if (animal == null) {
            throw new IllegalArgumentException(
                    "Animal details are required");
        }

        if (requiredSkills == null || requiredEquipment == null) {
            throw new IllegalArgumentException(
                    "Required skills and equipment cannot be null");
        }

        // Generate a unique ID using AtomicInteger
        String incidentId = String.format(
                "INC-%04d",
                incidentCounter.getAndIncrement());

        // Create incident
        RescueIncident incident = new RescueIncident(
                incidentId,
                animal,
                location,
                immediateDanger,
                description,
                reporterContact,
                environmentalRisk,
                requiredSkills,
                requiredEquipment);

        /*
         * Priority calculation happens outside the synchronized block.
         * Multiple worker threads can calculate priorities concurrently.
         */
        String priority =
                priorityCalculator.calculatePriority(incident);

        /*
         * Only the shared data updates and file operations are synchronized.
         */
        synchronized (this) {

            incidents.add(incident);

            incidentPriorities.put(incidentId, priority);

            incidentStatuses.put(
                    incidentId,
                    "Pending Assignment");

            try {

                fileManager.saveIncident(incident);
                fileManager.saveStatuses(incidentStatuses);

                return incident;

            } catch (RuntimeException e) {

                // Roll back in-memory changes
                incidents.remove(incident);
                incidentPriorities.remove(incidentId);
                incidentStatuses.remove(incidentId);

                throw e;
            }
        }
    }

    // =====================================================
    // RESCUE TEAM REGISTRATION
    // =====================================================

    public synchronized void registerTeam(Rescueteam team) {

        if (team == null) {
            throw new IllegalArgumentException(
                    "Rescue team cannot be null");
        }

        if (findTeamById(team.getTeamId()) != null) {
            throw new IllegalArgumentException(
                    "Duplicate team ID: " + team.getTeamId());
        }

        teams.add(team);

        try {

            fileManager.saveTeams(teams);

        } catch (RuntimeException e) {

            teams.remove(team);

            throw e;
        }
    }

    // =====================================================
    // TEAM RECOMMENDATION
    // =====================================================

    /*
     * Find suitable teams for an incident.
     *
     * First, take a safe snapshot of the incident and teams.
     * Then perform matching outside the synchronized block.
     */
    public List<Rescueteam> findSuitableTeams(String incidentId) {

        RescueIncident incident;
        List<Rescueteam> teamSnapshot;

        synchronized (this) {

            incident = findIncidentById(incidentId);

            if (incident == null) {
                throw new IllegalArgumentException(
                        "Incident not found: " + incidentId);
            }

            if (!"Pending Assignment".equalsIgnoreCase(
                    incidentStatuses.get(incidentId))) {

                throw new IllegalStateException(
                        "Only pending incidents can be assigned");
            }

            teamSnapshot = new ArrayList<>(teams);
        }

        /*
         * Team matching happens outside the manager lock.
         * Multiple team searches can therefore run concurrently.
         */
        return teamMatcher.findSuitableTeams(
                incident,
                teamSnapshot,
                incident.getRequiredSkills(),
                incident.getRequiredEquipment());
    }

    // =====================================================
    // COORDINATOR-CONTROLLED TEAM ASSIGNMENT
    // =====================================================

    public synchronized void assignTeam(
            String incidentId,
            String teamId) {

        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Incident ID is required");
        }

        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Team ID is required");
        }

        RescueIncident incident = findIncidentById(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident not found: " + incidentId);
        }

        if (!"Pending Assignment".equalsIgnoreCase(
                incidentStatuses.get(incidentId))) {

            throw new IllegalStateException(
                    "Incident is not awaiting assignment");
        }

        // Recheck suitability before assigning
        List<Rescueteam> suitableTeams = findSuitableTeams(incidentId);

        Rescueteam selectedTeam = null;

        for (Rescueteam team : suitableTeams) {

            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                selectedTeam = team;
                break;
            }
        }

        if (selectedTeam == null) {
            throw new IllegalArgumentException(
                    "Selected team is unavailable or does not meet "
                            + "the incident requirements");
        }

        String previousStatus = incidentStatuses.get(incidentId);

        // Assign workload
        selectedTeam.assignIncident();

        // Update in-memory records
        assignedTeams.put(incidentId, selectedTeam);

        incidentStatuses.put(incidentId, "Assigned");

        try {

            saveAssignmentRecords();

            fileManager.saveStatuses(incidentStatuses);

            fileManager.saveTeams(teams);

        } catch (RuntimeException e) {

            // Roll back in-memory assignment
            selectedTeam.completeIncident();

            assignedTeams.remove(incidentId);

            incidentStatuses.put(
                    incidentId,
                    previousStatus);

            throw e;
        }
    }

    // =====================================================
    // INCIDENT STATUS MANAGEMENT
    // =====================================================

    public synchronized void updateIncidentStatus(
            String incidentId,
            String newStatus) {

        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Incident ID is required");
        }

        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Incident status is required");
        }

        if (!incidentStatuses.containsKey(incidentId)) {
            throw new IllegalArgumentException(
                    "Incident not found: " + incidentId);
        }

        String status = newStatus.trim();

        boolean validStatus =
                status.equalsIgnoreCase("Pending Assignment")
                        || status.equalsIgnoreCase("Assigned")
                        || status.equalsIgnoreCase("In Progress")
                        || status.equalsIgnoreCase("Completed");

        if (!validStatus) {
            throw new IllegalArgumentException(
                    "Invalid incident status");
        }

        String previousStatus = incidentStatuses.get(incidentId);

        if (previousStatus.equalsIgnoreCase("Completed")) {
            throw new IllegalStateException(
                    "Completed incidents cannot be updated");
        }

        if (status.equalsIgnoreCase("Assigned")
                || status.equalsIgnoreCase("In Progress")
                || status.equalsIgnoreCase("Completed")) {

            if (!assignedTeams.containsKey(incidentId)) {
                throw new IllegalStateException(
                        "A rescue team must be assigned first");
            }
        }

        Rescueteam assignedTeam = assignedTeams.get(incidentId);

        // Release workload when incident is completed
        if (status.equalsIgnoreCase("Completed")
                && !previousStatus.equalsIgnoreCase("Completed")) {

            assignedTeam.completeIncident();
        }

        incidentStatuses.put(incidentId, status);

        try {

            fileManager.saveStatuses(incidentStatuses);
            fileManager.saveTeams(teams);

        } catch (RuntimeException e) {

            // Restore previous workload and status
            if (status.equalsIgnoreCase("Completed")
                    && assignedTeam != null) {

                assignedTeam.assignIncident();
            }

            incidentStatuses.put(incidentId, previousStatus);

            throw e;
        }
    }

    // =====================================================
    // SEARCH AND RETRIEVAL
    // =====================================================

    private RescueIncident findIncidentById(String incidentId) {

        if (incidentId == null) {
            return null;
        }

        for (RescueIncident incident : incidents) {

            if (incident.getIncidentId()
                    .equalsIgnoreCase(incidentId)) {

                return incident;
            }
        }

        return null;
    }

    private Rescueteam findTeamById(String teamId) {

        if (teamId == null) {
            return null;
        }

        for (Rescueteam team : teams) {

            if (team.getTeamId().equalsIgnoreCase(teamId)) {
                return team;
            }
        }

        return null;
    }

    public synchronized List<RescueIncident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    public synchronized List<Rescueteam> getAllTeams() {
        return new ArrayList<>(teams);
    }

    public synchronized String getIncidentPriority(String incidentId) {
        return incidentPriorities.get(incidentId);
    }

    public synchronized String getIncidentStatus(String incidentId) {
        return incidentStatuses.get(incidentId);
    }

    public synchronized Rescueteam getAssignedTeam(String incidentId) {
        return assignedTeams.get(incidentId);
    }

    public synchronized List<RescueIncident> getPendingIncidents() {

        List<RescueIncident> pending = new ArrayList<>();

        for (RescueIncident incident : incidents) {

            String status =
                    incidentStatuses.get(incident.getIncidentId());

            if ("Pending Assignment".equalsIgnoreCase(status)) {
                pending.add(incident);
            }
        }

        return pending;
    }

    // Return incidents ordered by priority
    public synchronized List<RescueIncident> getIncidentsByPriority() {

        List<RescueIncident> sorted = new ArrayList<>(incidents);

        sorted.sort((first, second) -> {

            return Integer.compare(
                    getPriorityValue(
                            incidentPriorities.get(first.getIncidentId())),
                    getPriorityValue(
                            incidentPriorities.get(second.getIncidentId()))
            );
        });

        return sorted;
    }

    private int getPriorityValue(String priority) {

        if (priority == null) {
            return 4;
        }

        switch (priority.toLowerCase()) {

            case "critical":
                return 1;

            case "high":
                return 2;

            case "medium":
                return 3;

            case "low":
                return 4;

            default:
                return 5;
        }
    }

    // =====================================================
    // FILE PERSISTENCE
    // =====================================================

    private void saveAssignmentRecords() {

        Map<String, String> assignments = new HashMap<>();

        for (Map.Entry<String, Rescueteam> entry :
                assignedTeams.entrySet()) {

            assignments.put(
                    entry.getKey(),
                    entry.getValue().getTeamId());
        }

        fileManager.saveAssignments(assignments);
    }

    // =====================================================
    // REPORT GENERATION
    // =====================================================

    public synchronized void generatePendingReport(
            String outputFile) {

        pendingReport.generate(
                fileManager, incidents, incidentStatuses, outputFile);
    }

    public synchronized void generateCompletedReport(
            String outputFile) {

        completedReport.generate(
                fileManager, incidents, incidentStatuses, outputFile);
    }
}