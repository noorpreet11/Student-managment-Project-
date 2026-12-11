import java.util.List;
import java.util.Map;

public class PriorityWiseReport implements Report {
    private final ReportService service;

    public PriorityWiseReport(ReportService service) {
        this.service = service;
    }

    @Override
    public void generate(List<Complaint> complaints) {
        System.out.println("\n--- Complaints by priority (High > Medium > Low) ---");
        Report.printList(service.sortByPriority(complaints));
        Map<String, Integer> counts = service.countByPriority(complaints);
        System.out.println("Count -> High: " + counts.getOrDefault("High", 0)
                + ", Medium: " + counts.getOrDefault("Medium", 0)
                + ", Low: " + counts.getOrDefault("Low", 0));
    }
}
