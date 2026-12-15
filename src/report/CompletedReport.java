package report;

import model.RescueIncident;
import persistence.FileManager;
import java.util.List;
import java.util.Map;

/** Generates a report containing completed incidents. */
public class CompletedReport extends AbstractReport {

    @Override
    public void generate(FileManager fileManager,
                         List<RescueIncident> incidents,
                         Map<String, String> statuses,
                         String outputFile) {
        fileManager.generateCompletedReport(incidents, statuses, outputFile);
    }
}
