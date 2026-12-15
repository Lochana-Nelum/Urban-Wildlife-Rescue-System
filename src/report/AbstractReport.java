package report;

import model.RescueIncident;
import persistence.FileManager;
import java.util.List;
import java.util.Map;

/** Common abstraction for generating incident reports. */
public abstract class AbstractReport {

    /** Each report type defines how its report is generated. */
    public abstract void generate(
            FileManager fileManager,
            List<RescueIncident> incidents,
            Map<String, String> statuses,
            String outputFile);
}
