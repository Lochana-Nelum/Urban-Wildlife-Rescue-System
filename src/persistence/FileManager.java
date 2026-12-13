package persistence;

import model.Animal;
import model.Equipment;
import model.Rescueteam;
import model.RescueIncident;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.Base64;

public class FileManager {

    private static final String INCIDENT_FILE = "incidents.csv";
    private static final String STATUS_FILE = "incident_statuses.csv";
    private static final String ASSIGNMENT_FILE = "incident_assignments.csv";
    private static final String TEAM_FILE = "rescue_teams.csv";

    // =====================================================
    // INCIDENT MANAGEMENT
    // =====================================================

    // Save a new incident
    public synchronized void saveIncident(RescueIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident cannot be null");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(INCIDENT_FILE, true))) {

            Animal animal = incident.getAnimal();

            List<String> values = new ArrayList<>();

            values.add(incident.getIncidentId());
            values.add(animal.getAnimalType());
            values.add(animal.getCondition());
            values.add(String.valueOf(animal.getNumberOfAnimals()));
            values.add(animal.getSpecialRequirements());
            values.add(incident.getLocation());
            values.add(String.valueOf(incident.isImmediateDanger()));
            values.add(incident.getDescription());
            values.add(incident.getReporterContact());
            values.add(incident.getEnvironmentalRisk());

            // New fields
            values.add(encodeList(incident.getRequiredSkills()));
            values.add(encodeList(incident.getRequiredEquipment()));

            writer.write(toCsv(values));
            writer.newLine();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to save incident", e);
        }
    }

    // Load existing incidents
    public synchronized List<RescueIncident> loadIncidents() {

        List<RescueIncident> incidents = new ArrayList<>();

        File file = new File(INCIDENT_FILE);

        if (!file.exists()) {
            return incidents;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {

                    List<String> data = parseCsv(line);

                    // Support old and new CSV formats
                    if (data.size() != 9
                            && data.size() != 10
                            && data.size() != 12) {

                        System.err.println(
                                "Skipping malformed incident record");

                        continue;
                    }

                    Animal animal = new Animal(
                            data.get(1),
                            data.get(2),
                            Integer.parseInt(data.get(3)),
                            data.get(4)
                    );

                    String environmentalRisk =
                            data.size() >= 10
                                    ? data.get(9)
                                    : "Low";

                    List<String> requiredSkills =
                            new ArrayList<>();

                    List<String> requiredEquipment =
                            new ArrayList<>();

                    // Read additional fields when available
                    if (data.size() == 12) {

                        requiredSkills =
                                decodeList(data.get(10));

                        requiredEquipment =
                                decodeList(data.get(11));
                    }

                    RescueIncident incident = new RescueIncident(
                            data.get(0),
                            animal,
                            data.get(5),
                            Boolean.parseBoolean(data.get(6)),
                            data.get(7),
                            data.get(8),
                            environmentalRisk,
                            requiredSkills,
                            requiredEquipment
                    );

                    incidents.add(incident);

                } catch (IllegalArgumentException e) {

                    System.err.println(
                            "Skipping invalid incident: "
                                    + e.getMessage());
                }
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to load incidents", e);
        }

        return incidents;
    }

    // =====================================================
    // INCIDENT STATUS MANAGEMENT
    // =====================================================

    // Save incident statuses
    public synchronized void saveStatuses(
            Map<String, String> statuses) {

        if (statuses == null) {
            throw new IllegalArgumentException(
                    "Statuses cannot be null");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(STATUS_FILE))) {

            for (Map.Entry<String, String> entry :
                    statuses.entrySet()) {

                writer.write(toCsv(Arrays.asList(
                        entry.getKey(),
                        entry.getValue()
                )));

                writer.newLine();
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to save statuses", e);
        }
    }

    // Load incident statuses
    public synchronized void loadStatuses(
            Map<String, String> statuses) {

        if (statuses == null) {
            throw new IllegalArgumentException(
                    "Statuses cannot be null");
        }

        File file = new File(STATUS_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {

                    List<String> data = parseCsv(line);

                    if (data.size() == 2) {

                        statuses.put(
                                data.get(0),
                                data.get(1));
                    }

                } catch (IllegalArgumentException e) {

                    System.err.println(
                            "Skipping invalid status record");
                }
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to load statuses", e);
        }
    }

    // =====================================================
    // TEAM ASSIGNMENT MANAGEMENT
    // =====================================================

    // Save incident-to-team assignments
    public synchronized void saveAssignments(
            Map<String, String> assignments) {

        if (assignments == null) {
            throw new IllegalArgumentException(
                    "Assignments cannot be null");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(ASSIGNMENT_FILE))) {

            for (Map.Entry<String, String> entry :
                    assignments.entrySet()) {

                writer.write(toCsv(Arrays.asList(
                        entry.getKey(),
                        entry.getValue()
                )));

                writer.newLine();
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to save assignments", e);
        }
    }

    // Load incident-to-team assignments
    public synchronized void loadAssignments(
            Map<String, String> assignments) {

        if (assignments == null) {
            throw new IllegalArgumentException(
                    "Assignments cannot be null");
        }

        File file = new File(ASSIGNMENT_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {

                    List<String> data = parseCsv(line);

                    if (data.size() == 2
                            && !data.get(0).trim().isEmpty()
                            && !data.get(1).trim().isEmpty()) {

                        assignments.put(
                                data.get(0),
                                data.get(1));
                    }

                } catch (IllegalArgumentException e) {

                    System.err.println(
                            "Skipping invalid assignment record");
                }
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to load assignments", e);
        }
    }

    // =====================================================
    // RESCUE TEAM MANAGEMENT
    // =====================================================

    // Save rescue teams
    public synchronized void saveTeams(
            List<Rescueteam> teams) {

        if (teams == null) {
            throw new IllegalArgumentException(
                    "Teams cannot be null");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(TEAM_FILE))) {

            for (Rescueteam team : teams) {

                if (team == null) {
                    continue;
                }

                List<String> values = new ArrayList<>();

                values.add(team.getTeamId());
                values.add(team.getTeamName());
                values.add(encodeList(team.getTeamMembers()));
                values.add(encodeList(team.getAnimalCategories()));
                values.add(encodeList(team.getSkills()));
                values.add(encodeEquipment(team.getEquipment()));
                values.add(team.getStatus());
                values.add(String.valueOf(
                        team.getMaxSimultaneousIncidents()));
                values.add(String.valueOf(
                        team.getCurrentWorkload()));

                writer.write(toCsv(values));
                writer.newLine();
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to save rescue teams", e);
        }
    }

    // Load rescue teams
    public synchronized List<Rescueteam> loadTeams() {

        List<Rescueteam> teams = new ArrayList<>();

        File file = new File(TEAM_FILE);

        if (!file.exists()) {
            return teams;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {

                    List<String> data = parseCsv(line);

                    if (data.size() != 9) {

                        System.err.println(
                                "Skipping malformed team record");

                        continue;
                    }

                    Rescueteam team = new Rescueteam(
                            data.get(0),
                            data.get(1),
                            decodeList(data.get(2)),
                            decodeList(data.get(3)),
                            decodeList(data.get(4)),
                            decodeEquipment(data.get(5)),
                            data.get(6),
                            Integer.parseInt(data.get(7))
                    );

                    int workload =
                            Integer.parseInt(data.get(8));

                    team.setCurrentWorkload(workload);

                    teams.add(team);

                } catch (IllegalArgumentException e) {

                    System.err.println(
                            "Skipping invalid team: "
                                    + e.getMessage());
                }
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to load rescue teams", e);
        }

        return teams;
    }

    // =====================================================
    // DATA ENCODING AND DECODING
    // =====================================================

    // Encode a list of strings
    private String encodeList(List<String> values) {

        if (values == null || values.isEmpty()) {
            return "";
        }

        List<String> encoded = new ArrayList<>();

        for (String value : values) {
            encoded.add(encode(value));
        }

        return String.join(".", encoded);
    }

    // Decode a list of strings
    private List<String> decodeList(String value) {

        List<String> decoded = new ArrayList<>();

        if (value == null || value.isEmpty()) {
            return decoded;
        }

        for (String item : value.split("\\.", -1)) {

            decoded.add(decode(item));
        }

        return decoded;
    }

    // Encode equipment information
    private String encodeEquipment(
            List<Equipment> equipmentList) {

        if (equipmentList == null
                || equipmentList.isEmpty()) {

            return "";
        }

        List<String> encodedEquipment = new ArrayList<>();

        for (Equipment equipment : equipmentList) {

            if (equipment == null) {
                continue;
            }

            List<String> details = Arrays.asList(
                    equipment.getEquipmentId(),
                    equipment.getEquipmentName(),
                    equipment.getDescription() == null
                            ? ""
                            : equipment.getDescription(),
                    String.valueOf(equipment.getQuantity()),
                    String.valueOf(equipment.isAvailable())
            );

            encodedEquipment.add(
                    encode(String.join("\n", details)));
        }

        return String.join(".", encodedEquipment);
    }

    // Decode equipment information
    private List<Equipment> decodeEquipment(String value) {

        List<Equipment> equipmentList = new ArrayList<>();

        if (value == null || value.isEmpty()) {
            return equipmentList;
        }

        for (String item : value.split("\\.", -1)) {

            List<String> details = Arrays.asList(
                    decode(item).split("\n", -1)
            );

            if (details.size() != 5) {

                throw new IllegalArgumentException(
                        "Invalid equipment record");
            }

            equipmentList.add(new Equipment(
                    details.get(0),
                    details.get(1),
                    details.get(2),
                    Integer.parseInt(details.get(3)),
                    Boolean.parseBoolean(details.get(4))
            ));
        }

        return equipmentList;
    }

    // Encode individual text using Base64
    private String encode(String value) {

        if (value == null) {
            value = "";
        }

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        value.getBytes(StandardCharsets.UTF_8));
    }

    // Decode Base64 text
    private String decode(String value) {

        return new String(
                Base64.getUrlDecoder().decode(value),
                StandardCharsets.UTF_8);
    }

    // =====================================================
    // REPORT GENERATION
    // =====================================================

    // Generate pending report
    public synchronized void generatePendingReport(
            List<RescueIncident> incidents,
            Map<String, String> statuses,
            String outputFile) {

        generateReport(
                incidents,
                statuses,
                outputFile,
                "Pending Assignment");
    }

    // Generate completed report
    public synchronized void generateCompletedReport(
            List<RescueIncident> incidents,
            Map<String, String> statuses,
            String outputFile) {

        generateReport(
                incidents,
                statuses,
                outputFile,
                "Completed");
    }

    // Generate a report based on status
    private void generateReport(
            List<RescueIncident> incidents,
            Map<String, String> statuses,
            String outputFile,
            String requiredStatus) {

        if (incidents == null || statuses == null) {

            throw new IllegalArgumentException(
                    "Incident list and statuses cannot be null");
        }

        if (outputFile == null || outputFile.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Output file is required");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(outputFile))) {

            writer.write(
                    "Incident ID,Animal,Condition,Number,Location,"
                            + "Immediate Danger,Environmental Risk,"
                            + "Reporter Contact,Required Skills,"
                            + "Required Equipment");

            writer.newLine();

            for (RescueIncident incident : incidents) {

                if (incident == null) {
                    continue;
                }

                String status = statuses.get(
                        incident.getIncidentId());

                if (!requiredStatus.equalsIgnoreCase(status)) {
                    continue;
                }

                Animal animal = incident.getAnimal();

                List<String> values = Arrays.asList(
                        incident.getIncidentId(),
                        animal.getAnimalType(),
                        animal.getCondition(),
                        String.valueOf(
                                animal.getNumberOfAnimals()),
                        incident.getLocation(),
                        String.valueOf(
                                incident.isImmediateDanger()),
                        incident.getEnvironmentalRisk(),
                        incident.getReporterContact(),
                        String.join("; ",
                                incident.getRequiredSkills()),
                        String.join("; ",
                                incident.getRequiredEquipment())
                );

                writer.write(toCsv(values));
                writer.newLine();
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to generate report", e);
        }
    }

    // =====================================================
    // CSV UTILITIES
    // =====================================================

    // Convert values into CSV format
    private String toCsv(List<String> values) {

        List<String> escapedValues = new ArrayList<>();

        for (String value : values) {

            if (value == null) {
                value = "";
            }

            escapedValues.add(
                    "\"" + value.replace("\"", "\"\"") + "\"");
        }

        return String.join(",", escapedValues);
    }

    // Parse CSV values, including commas inside quotation marks
    private List<String> parseCsv(String line) {

        List<String> values = new ArrayList<>();

        StringBuilder value = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    value.append('"');
                    i++;

                } else {

                    insideQuotes = !insideQuotes;
                }

            } else if (current == ',' && !insideQuotes) {

                values.add(value.toString());
                value.setLength(0);

            } else {

                value.append(current);
            }
        }

        if (insideQuotes) {

            throw new IllegalArgumentException(
                    "Malformed CSV quotation marks");
        }

        values.add(value.toString());

        return values;
    }
}