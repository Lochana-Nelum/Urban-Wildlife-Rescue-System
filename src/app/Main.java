package app;

import manager.RescueCoordinator;
import model.Animal;
import model.Equipment;
import model.RescueIncident;
import model.Rescueteam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletionException;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static RescueCoordinator coordinator;

    public static void main(String[] args) {

        // Empty list allows the coordinator to load saved teams from CSV.
        coordinator = new RescueCoordinator(new ArrayList<>());

        System.out.println("==============================================");
        System.out.println("     URBAN WILDLIFE RESCUE SYSTEM");
        System.out.println("==============================================");
        System.out.println("Wildlife Rescue Coordination Application");
        System.out.println();

        System.out.println("Saved records loaded successfully.");
        System.out.println("Rescue teams: " + coordinator.getAllTeams().size());
        System.out.println("Incidents: " + coordinator.getAllIncidents().size());

        boolean running = true;

        while (running) {

            displayMenu();

            int choice = readInt("Enter your choice: ");

            try {

                switch (choice) {

                    case 1:
                        reportIncident();
                        break;

                    case 2:
                        viewAllIncidents();
                        break;

                    case 3:
                        viewPendingIncidents();
                        break;

                    case 4:
                        searchSuitableTeams();
                        break;

                    case 5:
                        assignRescueTeam();
                        break;

                    case 6:
                        updateIncidentStatus();
                        break;

                    case 7:
                        registerRescueTeam();
                        break;

                    case 8:
                        viewRescueTeams();
                        break;

                    case 9:
                        generateReports();
                        break;

                    case 10:
                        demonstrateConcurrentOperations();
                        break;

                    case 0:
                        running = false;
                        System.out.println("\nClosing Rescue System...");
                        break;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } catch (IllegalArgumentException |
                     IllegalStateException e) {

                System.out.println("\nOperation unsuccessful: " + e.getMessage());

            } catch (CompletionException e) {

                System.out.println("\nConcurrent operation failed: "
                        + e.getCause().getMessage());

            } catch (Exception e) {

                System.out.println("\nUnexpected error: " + e.getMessage());
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }

        coordinator.close();
        scanner.close();

        System.out.println("Rescue System closed successfully.");
    }

    // ==========================================
    // MAIN MENU
    // ==========================================

    private static void displayMenu() {

        System.out.println("\n==============================================");
        System.out.println("                 MAIN MENU");
        System.out.println("==============================================");

        System.out.println("1.  Report New Rescue Incident");
        System.out.println("2.  View All Incidents");
        System.out.println("3.  View Pending Incidents");
        System.out.println("4.  Search Suitable Rescue Teams");
        System.out.println("5.  Assign Rescue Team");
        System.out.println("6.  Update Incident Status");
        System.out.println("7.  Register New Rescue Team");
        System.out.println("8.  View Rescue Teams and Workloads");
        System.out.println("9.  Generate Reports");
        System.out.println("10. Concurrent Operations");
        System.out.println("0.  Exit");

        System.out.println("==============================================");
    }

    // ==========================================
    // 1. REPORT INCIDENT
    // ==========================================

    private static void reportIncident() {

        System.out.println("\n===== NEW INCIDENT REPORT =====");

        String animalType = readText("Animal type: ");

        String condition = readText(
                "Animal condition (Healthy/Injured/Trapped/Sick/Weak/Displaced/Severe): "
        );

        int numberOfAnimals = readInt("Number of animals: ");

        String specialRequirements = readText(
                "Special requirements (enter None if not applicable): "
        );

        String location = readText("Incident location: ");

        boolean immediateDanger = readYesNo(
                "Is the animal in immediate danger? (yes/no): "
        );

        String environmentalRisk = readRiskLevel();

        String description = readText("Incident description: ");

        String reporterContact = readText("Reporter contact: ");

        List<String> requiredSkills = readList(
                "Required rescue skills (comma separated, or None): "
        );

        List<String> requiredEquipment = readList(
                "Required equipment (comma separated, or None): "
        );

        RescueIncident incident = coordinator.reportIncident(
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
        );

        System.out.println("\nIncident registered successfully!");
        System.out.println("----------------------------------------------");

        System.out.println("Incident ID: " + incident.getIncidentId());

        System.out.println("Priority: "
                + coordinator.getIncidentPriority(incident.getIncidentId()));

        System.out.println("Status: "
                + coordinator.getIncidentStatus(incident.getIncidentId()));

        System.out.println("----------------------------------------------");
    }

    // ==========================================
    // 2. VIEW ALL INCIDENTS
    // ==========================================

    private static void viewAllIncidents() {

        System.out.println("\n===== ALL RESCUE INCIDENTS =====");

        List<RescueIncident> incidents =
                coordinator.getIncidentsByPriority();

        if (incidents.isEmpty()) {

            System.out.println("No incidents registered.");
            return;
        }

        for (RescueIncident incident : incidents) {

            displayIncident(incident);
        }

        System.out.println("\nTotal incidents: " + incidents.size());
    }

    // ==========================================
    // 3. VIEW PENDING INCIDENTS
    // ==========================================

    private static void viewPendingIncidents() {

        System.out.println("\n===== PENDING INCIDENTS =====");

        List<RescueIncident> incidents =
                coordinator.getPendingIncidents();

        if (incidents.isEmpty()) {

            System.out.println("There are no pending incidents.");
            return;
        }

        for (RescueIncident incident : incidents) {

            displayIncident(incident);
        }

        System.out.println("\nPending incidents: " + incidents.size());
    }

    // ==========================================
    // DISPLAY INCIDENT DETAILS
    // ==========================================

    private static void displayIncident(RescueIncident incident) {

        Animal animal = incident.getAnimal();

        String incidentId = incident.getIncidentId();

        System.out.println("\n----------------------------------------------");

        System.out.println("Incident ID: " + incidentId);

        System.out.println("Animal: " + animal.getAnimalType());

        System.out.println("Condition: " + animal.getCondition());

        System.out.println("Number of animals: "
                + animal.getNumberOfAnimals());

        System.out.println("Location: " + incident.getLocation());

        System.out.println("Immediate danger: "
                + incident.isImmediateDanger());

        System.out.println("Environmental risk: "
                + incident.getEnvironmentalRisk());

        System.out.println("Priority: "
                + coordinator.getIncidentPriority(incidentId));

        System.out.println("Status: "
                + coordinator.getIncidentStatus(incidentId));

        Rescueteam assignedTeam =
                coordinator.getAssignedTeam(incidentId);

        if (assignedTeam != null) {

            System.out.println("Assigned team: "
                    + assignedTeam.getTeamName()
                    + " (" + assignedTeam.getTeamId() + ")");

        } else {

            System.out.println("Assigned team: Not assigned");
        }

        System.out.println("Reporter contact: "
                + incident.getReporterContact());

        System.out.println("Description: "
                + incident.getDescription());

        System.out.println("Required skills: "
                + incident.getRequiredSkills());

        System.out.println("Required equipment: "
                + incident.getRequiredEquipment());
    }

    // ==========================================
    // 4. SEARCH SUITABLE TEAMS
    // ==========================================

    private static void searchSuitableTeams() {

        System.out.println("\n===== SEARCH SUITABLE TEAMS =====");

        String incidentId = readText("Enter incident ID: ");

        List<Rescueteam> suitableTeams =
                coordinator.findSuitableTeamsAsync(incidentId).join();

        if (suitableTeams.isEmpty()) {

            System.out.println("No suitable rescue teams found.");
            return;
        }

        System.out.println("\nSuitable rescue teams:");

        for (Rescueteam team : suitableTeams) {

            System.out.println("----------------------------------------------");

            System.out.println("Team ID: " + team.getTeamId());

            System.out.println("Team name: " + team.getTeamName());

            System.out.println("Skills: " + team.getSkills());

            System.out.println("Equipment: "
                    + getEquipmentNames(team.getEquipment()));

            System.out.println("Workload: "
                    + team.getCurrentWorkload()
                    + "/" + team.getMaxSimultaneousIncidents());

            System.out.println("Status: " + team.getStatus());
        }

        System.out.println("----------------------------------------------");
        System.out.println("Search completed. No team has been assigned yet.");
    }

    // ==========================================
    // 5. ASSIGN RESCUE TEAM
    // ==========================================

    private static void assignRescueTeam() {

        System.out.println("\n===== ASSIGN RESCUE TEAM =====");

        String incidentId = readText("Enter incident ID: ");

        List<Rescueteam> suitableTeams =
                coordinator.findSuitableTeamsAsync(incidentId).join();

        if (suitableTeams.isEmpty()) {

            System.out.println("No suitable teams are currently available.");
            return;
        }

        System.out.println("\nRecommended teams:");

        for (Rescueteam team : suitableTeams) {

            System.out.println(
                    team.getTeamId() + " - "
                            + team.getTeamName()
                            + " (Workload: "
                            + team.getCurrentWorkload()
                            + "/" + team.getMaxSimultaneousIncidents()
                            + ")"
            );
        }

        String teamId = readText(
                "\nEnter the team ID you want to assign: "
        );

        coordinator.assignTeam(incidentId, teamId);

        System.out.println("\nTeam assigned successfully!");

        System.out.println("Incident: " + incidentId);

        System.out.println("Assigned team: " + teamId);
    }

    // ==========================================
    // 6. UPDATE INCIDENT STATUS
    // ==========================================

    private static void updateIncidentStatus() {

        System.out.println("\n===== UPDATE INCIDENT STATUS =====");

        String incidentId = readText("Enter incident ID: ");

        System.out.println("\nAvailable statuses:");

        System.out.println("1. Assigned");
        System.out.println("2. In Progress");
        System.out.println("3. Completed");

        int choice = readInt("Select new status: ");

        String status;

        switch (choice) {

            case 1:
                status = "Assigned";
                break;

            case 2:
                status = "In Progress";
                break;

            case 3:
                status = "Completed";
                break;

            default:
                System.out.println("Invalid status selection.");
                return;
        }

        coordinator.updateIncidentStatus(incidentId, status);

        System.out.println("\nIncident status updated successfully.");

        System.out.println("New status: " + status);
    }

    // ==========================================
    // 7. REGISTER RESCUE TEAM
    // ==========================================

    private static void registerRescueTeam() {

        System.out.println("\n===== REGISTER RESCUE TEAM =====");

        String teamId = readText("Team ID: ");

        String teamName = readText("Team name: ");

        List<String> members = readList(
                "Team members (comma separated): "
        );

        List<String> animalCategories = readList(
                "Animal categories (comma separated): "
        );

        List<String> skills = readList(
                "Rescue skills (comma separated, or None): "
        );

        int maximumIncidents = readInt(
                "Maximum simultaneous incidents: "
        );

        List<Equipment> equipmentList = new ArrayList<>();

        boolean addEquipment = readYesNo(
                "Do you want to add equipment? (yes/no): "
        );

        while (addEquipment) {

            System.out.println("\nEquipment details:");

            String equipmentId = readText("Equipment ID: ");

            String equipmentName = readText("Equipment name: ");

            String description = readText("Description: ");

            int quantity = readInt("Quantity: ");

            Equipment equipment = new Equipment(
                    equipmentId,
                    equipmentName,
                    description,
                    quantity,
                    quantity > 0
            );

            equipmentList.add(equipment);

            addEquipment = readYesNo(
                    "Add another equipment item? (yes/no): "
            );
        }

        Rescueteam team = new Rescueteam(
                teamId,
                teamName,
                members,
                animalCategories,
                skills,
                equipmentList,
                "Available",
                maximumIncidents
        );

        coordinator.registerTeam(team);

        System.out.println("\nRescue team registered successfully!");

        System.out.println("Team ID: " + team.getTeamId());

        System.out.println("Team name: " + team.getTeamName());
    }

    // ==========================================
    // 8. VIEW RESCUE TEAMS
    // ==========================================

    private static void viewRescueTeams() {

        System.out.println("\n===== RESCUE TEAMS =====");

        List<Rescueteam> teams = coordinator.getAllTeams();

        if (teams.isEmpty()) {

            System.out.println("No rescue teams registered.");
            return;
        }

        for (Rescueteam team : teams) {

            System.out.println("\n----------------------------------------------");

            System.out.println("Team ID: " + team.getTeamId());

            System.out.println("Team name: " + team.getTeamName());

            System.out.println("Members: " + team.getTeamMembers());

            System.out.println("Animal categories: "
                    + team.getAnimalCategories());

            System.out.println("Skills: " + team.getSkills());

            System.out.println("Equipment: "
                    + getEquipmentNames(team.getEquipment()));

            System.out.println("Status: " + team.getStatus());

            System.out.println("Current workload: "
                    + team.getCurrentWorkload()
                    + "/" + team.getMaxSimultaneousIncidents());
        }

        System.out.println("\nTotal rescue teams: " + teams.size());
    }

    // ==========================================
    // 9. GENERATE REPORTS
    // ==========================================

    private static void generateReports() {

        System.out.println("\n===== GENERATE REPORTS =====");

        System.out.println("1. Generate pending incident report");
        System.out.println("2. Generate completed incident report");
        System.out.println("3. Generate both reports");

        int choice = readInt("Select report: ");

        switch (choice) {

            case 1:

                coordinator.generatePendingReport("pending_report.csv");

                System.out.println("Pending report generated successfully.");
                break;

            case 2:

                coordinator.generateCompletedReport("completed_report.csv");

                System.out.println("Completed report generated successfully.");
                break;

            case 3:

                coordinator.generatePendingReport("pending_report.csv");

                coordinator.generateCompletedReport("completed_report.csv");

                System.out.println("Both reports generated successfully.");
                break;

            default:

                System.out.println("Invalid selection.");
        }
    }

    // ==========================================
    // 10. CONCURRENT OPERATIONS
    // ==========================================

    private static void demonstrateConcurrentOperations() {

        System.out.println("\n===== CONCURRENT OPERATIONS =====");

        System.out.println("Calculating priorities concurrently...");

        var priorities =
                coordinator.calculatePrioritiesAsync().join();

        System.out.println("Priority calculations completed.");

        System.out.println("Total priority results: " + priorities.size());

        System.out.println("\nSearching teams for pending incidents...");

        var results =
                coordinator.searchTeamsForPendingIncidentsAsync().join();

        System.out.println("Concurrent team searches completed.");

        System.out.println("Incidents searched: " + results.size());

        System.out.println("\nConcurrent operations completed successfully.");
    }

    // ==========================================
    // INPUT HELPER METHODS
    // ==========================================

    private static String readText(String message) {

        System.out.print(message);

        String value = scanner.nextLine().trim();

        if (value.isEmpty()) {

            throw new IllegalArgumentException(
                    "This field cannot be empty."
            );
        }

        return value;
    }

    private static int readInt(String message) {

        System.out.print(message);

        try {

            int value = Integer.parseInt(scanner.nextLine().trim());

            if (value <= 0) {

                throw new IllegalArgumentException(
                        "Enter a number greater than zero."
                );
            }

            return value;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Please enter a valid whole number."
            );
        }
    }

    private static boolean readYesNo(String message) {

        System.out.print(message);

        String answer = scanner.nextLine().trim();

        if (answer.equalsIgnoreCase("yes")
                || answer.equalsIgnoreCase("y")) {

            return true;
        }

        if (answer.equalsIgnoreCase("no")
                || answer.equalsIgnoreCase("n")) {

            return false;
        }

        throw new IllegalArgumentException(
                "Please enter yes or no."
        );
    }

    private static List<String> readList(String message) {

        System.out.print(message);

        String input = scanner.nextLine().trim();

        if (input.isEmpty() || input.equalsIgnoreCase("None")) {

            return new ArrayList<>();
        }

        List<String> values = new ArrayList<>();

        for (String item : input.split(",")) {

            String value = item.trim();

            if (!value.isEmpty()) {
                values.add(value);
            }
        }

        return values;
    }

    private static String readRiskLevel() {

        System.out.println("\nEnvironmental risk:");

        System.out.println("1. High");
        System.out.println("2. Medium");
        System.out.println("3. Low");

        int choice = readInt("Select risk level: ");

        switch (choice) {

            case 1:
                return "High";

            case 2:
                return "Medium";

            case 3:
                return "Low";

            default:
                throw new IllegalArgumentException(
                        "Invalid environmental risk selection."
                );
        }
    }

    private static String getEquipmentNames(List<Equipment> equipment) {

        List<String> names = new ArrayList<>();

        for (Equipment item : equipment) {

            names.add(
                    item.getEquipmentName()
                            + " (Quantity: " + item.getQuantity() + ")"
            );
        }

        return names.toString();
    }
}