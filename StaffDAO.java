import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {
    private static final String SELECT =
        "SELECT s.*, c.category_name, c.description FROM staff s "
      + "JOIN maintenance_categories c ON s.category_id = c.category_id ";

    public void insert(StaffMember s) throws SQLException {
        String sql = "INSERT INTO staff (staff_name, category_id, contact_number, availability_status) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getStaffName());
            ps.setInt(2, s.getWorkCategory().getCategoryId());
            ps.setString(3, s.getContactNumber());
            ps.setBoolean(4, s.isAvailable());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setStaffId(keys.getInt(1));
            }
        }
    }

    public List<StaffMember> findAll() throws SQLException {
        return query(SELECT + "ORDER BY s.staff_id", null);
    }

    public List<StaffMember> findByCategory(int categoryId) throws SQLException {
        return query(SELECT + "WHERE s.category_id = ? ORDER BY s.staff_id", categoryId);
    }

    public void updateAvailability(int staffId, boolean available) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE staff SET availability_status = ? WHERE staff_id = ?")) {
            ps.setBoolean(1, available);
            ps.setInt(2, staffId);
            ps.executeUpdate();
        }
    }

    private List<StaffMember> query(String sql, Integer param) throws SQLException {
        List<StaffMember> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MaintenanceCategory cat = new MaintenanceCategory(rs.getInt("category_id"),
                            rs.getString("category_name"), rs.getString("description"));
                    list.add(new StaffMember(rs.getInt("staff_id"), rs.getString("staff_name"),
                            cat, rs.getString("contact_number"), rs.getBoolean("availability_status")));
                }
            }
        }
        return list;
    }
}
