import java.util.List;

public class UnresolvedReport implements Report {
    private final ReportService service;

    public UnresolvedReport(ReportService service) {
        this.service = service;
    }

    @Override
    public void generate(List<Complaint> complaints) {
        System.out.println("\n--- Unresolved complaints ---");
        Report.printList(service.sortByPriority(service.getUnresolved(complaints)));
    }
}
