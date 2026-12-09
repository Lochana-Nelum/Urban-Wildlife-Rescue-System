package persistence;

import model.Animal;
import model.RescueIncident;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileManager {

    private static final String INCIDENT_FILE = "incidents.csv";
    private static final String STATUS_FILE = "incident_statuses.csv";

    // Save an incident to CSV
    public synchronized void saveIncident(RescueIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null");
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

            writer.write(toCsv(values));
            writer.newLine();

        } catch (IOException e) {
            throw new RuntimeException("Unable to save incident", e);
        }
    }

    // Load incidents from CSV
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

                    if (data.size() != 9) {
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

                    RescueIncident incident = new RescueIncident(
                            data.get(0),
                            animal,
                            data.get(5),
                            Boolean.parseBoolean(data.get(6)),
                            data.get(7),
                            data.get(8)
                    );

                    incidents.add(incident);

                } catch (IllegalArgumentException e) {
                    System.err.println(
                            "Skipping invalid incident: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Unable to load incidents", e);
        }

        return incidents;
    }

    // Save incident statuses
    public synchronized void saveStatuses(Map<String, String> statuses) {

        if (statuses == null) {
            throw new IllegalArgumentException(
                    "Statuses cannot be null");
        }

        Path filePath = Path.of(STATUS_FILE).toAbsolutePath();

        try {
            // Create parent directory if necessary
            Path parentDirectory = filePath.getParent();

            if (parentDirectory != null) {
                Files.createDirectories(parentDirectory);
            }

            // Write statuses to CSV
            try (BufferedWriter writer = Files.newBufferedWriter(
                    filePath,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE)) {

                for (Map.Entry<String, String> entry : statuses.entrySet()) {

                    List<String> values = new ArrayList<>();

                    values.add(entry.getKey());
                    values.add(entry.getValue());

                    writer.write(toCsv(values));
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to save statuses to: " + filePath, e);
        }
    }

    // Load incident statuses
    public synchronized void loadStatuses(Map<String, String> statuses) {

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

                List<String> data = parseCsv(line);

                if (data.size() == 2) {
                    statuses.put(data.get(0), data.get(1));
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Unable to load statuses", e);
        }
    }

    // Generate pending report
    public void generatePendingReport(
            List<RescueIncident> incidents,
            Map<String, String> statuses,
            String outputFile) {

        generateReport(
                incidents, statuses, outputFile, "Pending Assignment");
    }

    // Generate completed report
    public void generateCompletedReport(
            List<RescueIncident> incidents,
            Map<String, String> statuses,
            String outputFile) {

        generateReport(
                incidents, statuses, outputFile, "Completed");
    }

    // Common report generation method
    private void generateReport(
            List<RescueIncident> incidents,
            Map<String, String> statuses,
            String outputFile,
            String requiredStatus) {

        if (incidents == null || statuses == null) {
            throw new IllegalArgumentException(
                    "Incident list and statuses cannot be null");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(outputFile))) {

            writer.write(
                    "Incident ID,Animal,Condition,Location,Reporter Contact");
            writer.newLine();

            for (RescueIncident incident : incidents) {

                String status = statuses.get(incident.getIncidentId());

                if (!requiredStatus.equalsIgnoreCase(status)) {
                    continue;
                }

                Animal animal = incident.getAnimal();

                List<String> values = new ArrayList<>();

                values.add(incident.getIncidentId());
                values.add(animal.getAnimalType());
                values.add(animal.getCondition());
                values.add(incident.getLocation());
                values.add(incident.getReporterContact());

                writer.write(toCsv(values));
                writer.newLine();
            }

        } catch (IOException e) {
            throw new RuntimeException("Unable to generate report", e);
        }
    }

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

    // Read CSV values correctly, including commas inside quotation marks
    private List<String> parseCsv(String line) {

        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                if (insideQuotes && i + 1 < line.length()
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