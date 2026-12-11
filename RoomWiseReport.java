import java.util.List;

public class RoomWiseReport implements Report {
    private final ReportService service;
    private final Room room;

    public RoomWiseReport(ReportService service, Room room) {
        this.service = service;
        this.room = room;
    }

    @Override
    public void generate(List<Complaint> complaints) {
        System.out.println("\n--- Complaints for room " + room.getRoomNumber() + " ---");
        Report.printList(service.getRoomComplaints(complaints, room.getRoomId()));
    }
}
