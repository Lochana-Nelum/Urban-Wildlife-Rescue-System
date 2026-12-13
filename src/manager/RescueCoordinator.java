package manager;

import model.Animal;
import model.Rescueteam;
import model.RescueIncident;
import service.PriorityCalculator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class RescueCoordinator implements AutoCloseable {

    private final IncidentManager incidentManager;
    private final ExecutorService executorService;
    private final PriorityCalculator priorityCalculator;

    // Constructor
    public RescueCoordinator(List<Rescueteam> teams) {

        this.incidentManager = new IncidentManager(teams);
        this.executorService = Executors.newFixedThreadPool(4);
        this.priorityCalculator = new PriorityCalculator();
    }

    // ==========================================
    // 1. INCIDENT REPORTING
    // ==========================================

    // Report incident using default environmental risk
    public RescueIncident reportIncident(
            String animalType,
            String condition,
            int numberOfAnimals,
            String specialRequirements,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        return reportIncident(
                animalType,
                condition,
                numberOfAnimals,
                specialRequirements,
                location,
                immediateDanger,
                description,
                reporterContact,
                "Low",
                requiredSkills,
                requiredEquipment
        );
    }

    // Report incident with environmental risk
    public RescueIncident reportIncident(
            String animalType,
            String condition,
            int numberOfAnimals,
            String specialRequirements,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            String environmentalRisk,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        Animal animal = new Animal(
                animalType,
                condition,
                numberOfAnimals,
                specialRequirements
        );

        return incidentManager.registerIncident(
                animal,
                location,
                immediateDanger,
                description,
                reporterContact,
                environmentalRisk,
                requiredSkills,
                requiredEquipment
        );
    }

    // Asynchronous incident reporting
    public CompletableFuture<RescueIncident> reportIncidentAsync(
            String animalType,
            String condition,
            int numberOfAnimals,
            String specialRequirements,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        return CompletableFuture.supplyAsync(
                () -> reportIncident(
                        animalType,
                        condition,
                        numberOfAnimals,
                        specialRequirements,
                        location,
                        immediateDanger,
                        description,
                        reporterContact,
                        requiredSkills,
                        requiredEquipment
                ),
                executorService
        );
    }

    // Asynchronous reporting with environmental risk
    public CompletableFuture<RescueIncident> reportIncidentAsync(
            String animalType,
            String condition,
            int numberOfAnimals,
            String specialRequirements,
            String location,
            boolean immediateDanger,
            String description,
            String reporterContact,
            String environmentalRisk,
            List<String> requiredSkills,
            List<String> requiredEquipment) {

        return CompletableFuture.supplyAsync(
                () -> reportIncident(
                        animalType,
                        condition,
                        numberOfAnimals,
                        specialRequirements,
                        location,
                        immediateDanger,
                        description,
                        reporterContact,
                        environmentalRisk,
                        requiredSkills,
                        requiredEquipment
                ),
                executorService
        );
    }

    // ==========================================
    // 2. PRIORITY CALCULATION
    // ==========================================

    public CompletableFuture<Map<String, String>>
    calculatePrioritiesAsync() {

        List<RescueIncident> incidents =
                new ArrayList<>(incidentManager.getAllIncidents());

        List<CompletableFuture<Map.Entry<String, String>>> tasks =
                new ArrayList<>();

        for (RescueIncident incident : incidents) {

            CompletableFuture<Map.Entry<String, String>> task =
                    CompletableFuture.supplyAsync(() -> {

                        String priority =
                                priorityCalculator.calculatePriority(incident);

                        return Map.entry(
                                incident.getIncidentId(),
                                priority
                        );

                    }, executorService);

            tasks.add(task);
        }

        CompletableFuture<?>[] taskArray =
                tasks.toArray(new CompletableFuture[0]);

        return CompletableFuture.allOf(taskArray)
                .thenApply(ignored -> {

                    Map<String, String> priorities = new HashMap<>();

                    for (CompletableFuture<Map.Entry<String, String>> task
                            : tasks) {

                        Map.Entry<String, String> result = task.join();

                        priorities.put(result.getKey(), result.getValue());
                    }

                    return priorities;
                });
    }

    // ==========================================
    // 3. RESCUE TEAM SEARCHING
    // ==========================================

    public CompletableFuture<List<Rescueteam>>
    findSuitableTeamsAsync(String incidentId) {

        return CompletableFuture.supplyAsync(
                () -> incidentManager.findSuitableTeams(incidentId),
                executorService
        );
    }

    public CompletableFuture<Map<String, List<Rescueteam>>>
    searchTeamsForPendingIncidentsAsync() {

        List<RescueIncident> pendingIncidents =
                new ArrayList<>(incidentManager.getPendingIncidents());

        List<CompletableFuture<Map.Entry<String, List<Rescueteam>>>> tasks =
                new ArrayList<>();

        for (RescueIncident incident : pendingIncidents) {

            CompletableFuture<Map.Entry<String, List<Rescueteam>>> task =
                    findSuitableTeamsAsync(incident.getIncidentId())
                            .thenApply(suitableTeams ->
                                    Map.entry(
                                            incident.getIncidentId(),
                                            suitableTeams
                                    )
                            );

            tasks.add(task);
        }

        CompletableFuture<?>[] taskArray =
                tasks.toArray(new CompletableFuture[0]);

        return CompletableFuture.allOf(taskArray)
                .thenApply(ignored -> {

                    Map<String, List<Rescueteam>> results = new HashMap<>();

                    for (CompletableFuture<Map.Entry<String, List<Rescueteam>>> task
                            : tasks) {

                        Map.Entry<String, List<Rescueteam>> result = task.join();

                        results.put(result.getKey(), result.getValue());
                    }

                    return results;
                });
    }

    // ==========================================
    // 4. RESCUE TEAM MANAGEMENT
    // ==========================================

    // Register a new rescue team
    public void registerTeam(Rescueteam team) {

        incidentManager.registerTeam(team);
    }

    // Retrieve all rescue teams
    public List<Rescueteam> getAllTeams() {

        return incidentManager.getAllTeams();
    }

    // Assign a rescue team
    public void assignTeam(String incidentId, String teamId) {

        incidentManager.assignTeam(incidentId, teamId);
    }

    // ==========================================
    // 5. INCIDENT INFORMATION
    // ==========================================

    public List<RescueIncident> getAllIncidents() {

        return incidentManager.getAllIncidents();
    }

    public CompletableFuture<List<RescueIncident>> getAllIncidentsAsync() {

        return CompletableFuture.supplyAsync(
                () -> incidentManager.getAllIncidents(),
                executorService
        );
    }

    public List<RescueIncident> getPendingIncidents() {

        return incidentManager.getPendingIncidents();
    }

    // Retrieve incidents ordered by priority
    public List<RescueIncident> getIncidentsByPriority() {

        return incidentManager.getIncidentsByPriority();
    }

    public String getIncidentPriority(String incidentId) {

        return incidentManager.getIncidentPriority(incidentId);
    }

    public String getIncidentStatus(String incidentId) {

        return incidentManager.getIncidentStatus(incidentId);
    }

    public Rescueteam getAssignedTeam(String incidentId) {

        return incidentManager.getAssignedTeam(incidentId);
    }

    public void updateIncidentStatus(String incidentId, String status) {

        incidentManager.updateIncidentStatus(incidentId, status);
    }

    // ==========================================
    // 6. REPORT GENERATION
    // ==========================================

    public void generatePendingReport(String outputFile) {

        incidentManager.generatePendingReport(outputFile);
    }

    public void generateCompletedReport(String outputFile) {

        incidentManager.generateCompletedReport(outputFile);
    }

    // ==========================================
    // 7. THREAD MANAGEMENT
    // ==========================================

    public void shutdown() {

        executorService.shutdown();

        try {

            if (!executorService.awaitTermination(
                    10, TimeUnit.SECONDS)) {

                executorService.shutdownNow();
            }

        } catch (InterruptedException e) {

            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {

        shutdown();
    }
}