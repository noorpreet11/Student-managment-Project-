import java.time.LocalDateTime;

public class Complaint {
    public static final String PENDING = "Pending";
    public static final String ASSIGNED = "Assigned";
    public static final String IN_PROGRESS = "In Progress";
    public static final String RESOLVED = "Resolved";

    private int complaintId;
    private Resident resident;
    private Room room;
    private MaintenanceCategory category;
    private String description;
    private String priority;
    private String status;
    private StaffMember assignedStaff;
    private LocalDateTime createdAt;

    // Used when a student submits a new complaint
    public Complaint(int complaintId, Resident resident, Room room,
                     MaintenanceCategory category, String description, String priority) {
        this.complaintId = complaintId;
        this.resident = resident;
        this.room = room;
        this.category = category;
        this.description = description;
        this.priority = priority;
        this.status = PENDING;
    }

    // Used when a complaint is loaded back from the database
    public Complaint(int complaintId, Resident resident, Room room,
                     MaintenanceCategory category, String description, String priority,
                     String status, StaffMember assignedStaff, LocalDateTime createdAt) {
        this(complaintId, resident, room, category, description, priority);
        this.status = status;
        this.assignedStaff = assignedStaff;
        this.createdAt = createdAt;
    }

    public int getComplaintId() { return complaintId; }
    public void setComplaintId(int complaintId) { this.complaintId = complaintId; }
    public Resident getResident() { return resident; }
    public Room getRoom() { return room; }
    public MaintenanceCategory getCategory() { return category; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public StaffMember getAssignedStaff() { return assignedStaff; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Status changes are validated so a complaint cannot skip steps
    public void assignTo(StaffMember staff) {
        if (!status.equals(PENDING)) {
            throw new IllegalStateException("Only a Pending complaint can be assigned (current: " + status + ")");
        }
        this.assignedStaff = staff;
        this.status = ASSIGNED;
    }

    public void markInProgress() {
        if (!status.equals(ASSIGNED)) {
            throw new IllegalStateException("Only an Assigned complaint can move to In Progress (current: " + status + ")");
        }
        this.status = IN_PROGRESS;
    }

    public void markResolved() {
        if (!status.equals(IN_PROGRESS)) {
            throw new IllegalStateException("Only an In Progress complaint can be Resolved (current: " + status + ")");
        }
        this.status = RESOLVED;
    }

    @Override
    public String toString() {
        String staff = (assignedStaff == null) ? "-" : assignedStaff.getStaffName();
        return String.format("%-4d %-8s %-12s %-7s %-12s %-15s %s",
                complaintId, room.getRoomNumber(), category.getCategoryName(),
                priority, status, staff, description);
    }

    public static String header() {
        return String.format("%-4s %-8s %-12s %-7s %-12s %-15s %s",
                "ID", "Room", "Category", "Prio", "Status", "Staff", "Description");
    }
}
