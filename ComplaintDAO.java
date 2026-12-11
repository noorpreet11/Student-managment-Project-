import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {
    private static final String SELECT =
        "SELECT cp.*, "
      + " r.student_name, r.roll_number, r.contact_number AS res_contact, "
      + " rm.room_number, rm.block_name, rm.floor_number, rm.capacity, "
      + " c.category_name, c.description AS cat_desc, "
      + " s.staff_name, s.category_id AS staff_cat, s.contact_number AS staff_contact, s.availability_status, "
      + " sc.category_name AS staff_cat_name, sc.description AS staff_cat_desc "
      + "FROM complaints cp "
      + "JOIN residents r ON cp.resident_id = r.resident_id "
      + "JOIN rooms rm ON cp.room_id = rm.room_id "
      + "JOIN maintenance_categories c ON cp.category_id = c.category_id "
      + "LEFT JOIN staff s ON cp.assigned_staff_id = s.staff_id "
      + "LEFT JOIN maintenance_categories sc ON s.category_id = sc.category_id ";

    public void saveComplaint(Complaint complaint) throws SQLException {
        String sql = "INSERT INTO complaints "
                   + "(resident_id, room_id, category_id, description, priority, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, complaint.getResident().getResidentId());
            ps.setInt(2, complaint.getRoom().getRoomId());
            ps.setInt(3, complaint.getCategory().getCategoryId());
            ps.setString(4, complaint.getDescription());
            ps.setString(5, complaint.getPriority());
            ps.setString(6, complaint.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) complaint.setComplaintId(keys.getInt(1));
            }
        }
    }

    public Complaint findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE cp.complaint_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Complaint> findAll() throws SQLException {
        List<Complaint> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY cp.complaint_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void updateAssignment(int complaintId, int staffId, String status) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE complaints SET assigned_staff_id = ?, status = ? WHERE complaint_id = ?")) {
            ps.setInt(1, staffId);
            ps.setString(2, status);
            ps.setInt(3, complaintId);
            ps.executeUpdate();
        }
    }

    public void updateStatus(int complaintId, String status) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE complaints SET status = ? WHERE complaint_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, complaintId);
            ps.executeUpdate();
        }
    }

    private Complaint map(ResultSet rs) throws SQLException {
        Room room = new Room(rs.getInt("room_id"), rs.getString("room_number"),
                rs.getString("block_name"), rs.getInt("floor_number"), rs.getInt("capacity"));
        Resident resident = new Resident(rs.getInt("resident_id"), rs.getString("student_name"),
                rs.getString("roll_number"), room, rs.getString("res_contact"));
        MaintenanceCategory category = new MaintenanceCategory(rs.getInt("category_id"),
                rs.getString("category_name"), rs.getString("cat_desc"));

        StaffMember staff = null;
        int staffId = rs.getInt("assigned_staff_id");
        if (!rs.wasNull()) {
            MaintenanceCategory staffCat = new MaintenanceCategory(rs.getInt("staff_cat"),
                    rs.getString("staff_cat_name"), rs.getString("staff_cat_desc"));
            staff = new StaffMember(staffId, rs.getString("staff_name"), staffCat,
                    rs.getString("staff_contact"), rs.getBoolean("availability_status"));
        }

        Timestamp created = rs.getTimestamp("created_at");
        return new Complaint(rs.getInt("complaint_id"), resident, room, category,
                rs.getString("description"), rs.getString("priority"), rs.getString("status"),
                staff, created == null ? null : created.toLocalDateTime());
    }
}
