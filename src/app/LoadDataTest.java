package app;

import manager.IncidentManager;
import model.RescueIncident;
import model.Rescueteam;

import java.util.Collections;
import java.util.List;

public class LoadDataTest {

    public static void main(String[] args) {

        System.out.println("SAVED INCIDENT DATA");
        System.out.println("----------------------------");

        // Create an empty rescue team list
        List<Rescueteam> teams = Collections.emptyList();

        // Create IncidentManager
        // Previously saved incidents will load automatically
        IncidentManager incidentManager =
                new IncidentManager(teams);

        // Retrieve saved incidents
        List<RescueIncident> incidents =
                incidentManager.getAllIncidents();

        // Display saved incident information
        for (RescueIncident incident : incidents) {

            String incidentId = incident.getIncidentId();

            System.out.println("Incident ID: " + incidentId);

            System.out.println(
                    "Animal: " +
                            incident.getAnimal().getAnimalType()
            );

            System.out.println(
                    "Location: " + incident.getLocation()
            );

            System.out.println(
                    "Status: " +
                            incidentManager.getIncidentStatus(incidentId)
            );

            System.out.println("----------------------------");
        }

        System.out.println("DATA LOADING TEST COMPLETED");
    }

}
