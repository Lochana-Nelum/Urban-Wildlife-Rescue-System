package app;

import manager.IncidentManager;
import model.Rescueteam;

import java.util.Collections;

public class TestDataCleanup {

    public static void main(String[] args) {

        IncidentManager manager =
                new IncidentManager(Collections.emptyList());

        String[] testIncidentIds = {
                "INC-0027",
                "INC-0028",
                "INC-0029"
        };

        for (String id : testIncidentIds) {

            if (manager.getAssignedTeam(id) != null) {

                manager.updateIncidentStatus(id, "Completed");

                System.out.println(
                        id + " marked as Completed."
                );

            } else {

                System.out.println(
                        id + " has no restored team assignment."
                );
            }
        }

        System.out.println("\nUPDATED TEAM WORKLOAD");

        for (Rescueteam team : manager.getAllTeams()) {

            System.out.println(
                    team.getTeamId() + ": "
                            + team.getCurrentWorkload()
            );
        }
    }
}
