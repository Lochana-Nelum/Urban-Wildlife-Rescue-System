package report;

import model.RescueIncident;
import persistence.FileManager;
import java.util.List;
import java.util.Map;

/** Generates a report containing incidents awaiting team assignment. */
public class PendingReport extends AbstractReport {

    @Override
    public void generate(FileManager fileManager,
                         List<RescueIncident> incidents,
                         Map<String, String> statuses,
                         String outputFile) {
        fileManager.generatePendingReport(incidents, statuses, outputFile);
    }
}
