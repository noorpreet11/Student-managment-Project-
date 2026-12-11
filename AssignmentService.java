import java.sql.SQLException;
import java.util.List;

public class AssignmentService {
    private StaffDAO staffDAO;
    private ComplaintDAO complaintDAO;

    public AssignmentService(StaffDAO staffDAO, ComplaintDAO complaintDAO) {
        this.staffDAO = staffDAO;
        this.complaintDAO = complaintDAO;
    }

    public StaffMember findSuitableStaff(Complaint complaint, List<StaffMember> staffList) {
        for (StaffMember staff : staffList) {
            boolean sameCategory = staff.getWorkCategory().getCategoryId()
                                   == complaint.getCategory().getCategoryId();
            if (sameCategory && staff.isAvailable()) {
                return staff;
            }
        }
        return null;
    }

    // Returns the assigned staff member, or null if nobody suitable is free
    public StaffMember assignComplaint(int complaintId) throws SQLException {
        Complaint complaint = complaintDAO.findById(complaintId);
        if (complaint == null) {
            throw new IllegalArgumentException("Complaint " + complaintId + " not found");
        }
        if (!complaint.getStatus().equals(Complaint.PENDING)) {
            throw new IllegalStateException("Complaint is already " + complaint.getStatus());
        }

        List<StaffMember> staffList = staffDAO.findByCategory(complaint.getCategory().getCategoryId());
        StaffMember staff = findSuitableStaff(complaint, staffList);
        if (staff == null) {
            return null; // complaint stays Pending
        }

        complaint.assignTo(staff);
        complaintDAO.updateAssignment(complaintId, staff.getStaffId(), complaint.getStatus());
        staffDAO.updateAvailability(staff.getStaffId(), false);
        return staff;
    }
}
