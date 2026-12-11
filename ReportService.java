import java.util.*;
import java.util.stream.Collectors;

public class ReportService {
    public static final Comparator<Complaint> PRIORITY_ORDER =
        Comparator.comparingInt((Complaint c) -> {
            switch (c.getPriority().toLowerCase()) {
                case "high":   return 1;
                case "medium": return 2;
                default:       return 3;
            }
        }).thenComparingInt(Complaint::getComplaintId);

    public List<Complaint> getUnresolved(List<Complaint> complaints) {
        return complaints.stream()
            .filter(c -> !c.getStatus().equalsIgnoreCase(Complaint.RESOLVED))
            .collect(Collectors.toList());
    }

    public List<Complaint> getRoomComplaints(List<Complaint> complaints, int roomId) {
        return complaints.stream()
            .filter(c -> c.getRoom().getRoomId() == roomId)
            .collect(Collectors.toList());
    }

    public List<Complaint> sortByPriority(List<Complaint> complaints) {
        List<Complaint> sorted = new ArrayList<>(complaints);
        sorted.sort(PRIORITY_ORDER);
        return sorted;
    }

    public Map<String, Integer> countByPriority(List<Complaint> complaints) {
        HashMap<String, Integer> priorityCount = new HashMap<>();
        for (Complaint complaint : complaints) {
            String priority = complaint.getPriority();
            priorityCount.put(priority, priorityCount.getOrDefault(priority, 0) + 1);
        }
        return priorityCount;
    }
}
