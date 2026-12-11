import java.sql.SQLException;

public class ComplaintService {
    private ComplaintDAO complaintDAO;
    private ResidentDAO residentDAO;
    private CategoryDAO categoryDAO;
    private StaffDAO staffDAO;

    public ComplaintService(ComplaintDAO complaintDAO, ResidentDAO residentDAO,
                            CategoryDAO categoryDAO, StaffDAO staffDAO) {
        this.complaintDAO = complaintDAO;
        this.residentDAO = residentDAO;
        this.categoryDAO = categoryDAO;
        this.staffDAO = staffDAO;
    }

    public boolean isValidPriority(String priority) {
        return priority != null && (priority.equalsIgnoreCase("Low")
            || priority.equalsIgnoreCase("Medium")
            || priority.equalsIgnoreCase("High"));
    }

    // "high" -> "High" so the value always matches the database ENUM
    private String normalise(String priority) {
        String p = priority.trim().toLowerCase();
        return Character.toUpperCase(p.charAt(0)) + p.substring(1);
    }

    public Complaint submitComplaint(String rollNumber, int categoryId,
                                     String priority, String description) throws SQLException {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Complaint description cannot be empty");
        }
        if (!isValidPriority(priority)) {
            throw new IllegalArgumentException("Priority must be Low, Medium or High");
        }
        Resident resident = residentDAO.findByRollNumber(rollNumber.trim());
        if (resident == null) {
            throw new IllegalArgumentException("No resident found with roll number " + rollNumber);
        }
        MaintenanceCategory category = categoryDAO.findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("No maintenance category with ID " + categoryId);
        }

        Complaint complaint = new Complaint(0, resident, resident.getRoom(), category,
                description.trim(), normalise(priority));
        complaintDAO.saveComplaint(complaint);
        return complaint;
    }

    public Complaint updateStatus(int complaintId, String newStatus) throws SQLException {
        Complaint complaint = complaintDAO.findById(complaintId);
        if (complaint == null) {
            throw new IllegalArgumentException("Complaint " + complaintId + " not found");
        }
        if (newStatus.equalsIgnoreCase(Complaint.IN_PROGRESS)) {
            complaint.markInProgress();
        } else if (newStatus.equalsIgnoreCase(Complaint.RESOLVED)) {
            complaint.markResolved();
            // Staff member becomes free for the next complaint
            staffDAO.updateAvailability(complaint.getAssignedStaff().getStaffId(), true);
        } else {
            throw new IllegalArgumentException("Status can only be changed to In Progress or Resolved here");
        }
        complaintDAO.updateStatus(complaintId, complaint.getStatus());
        return complaint;
    }
}
