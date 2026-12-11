import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public void insert(MaintenanceCategory c) throws SQLException {
        String sql = "INSERT INTO maintenance_categories (category_name, description) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCategoryName());
            ps.setString(2, c.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setCategoryId(keys.getInt(1));
            }
        }
    }

    public MaintenanceCategory findById(int id) throws SQLException {
        String sql = "SELECT * FROM maintenance_categories WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<MaintenanceCategory> findAll() throws SQLException {
        List<MaintenanceCategory> list = new ArrayList<>();
        String sql = "SELECT * FROM maintenance_categories ORDER BY category_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private MaintenanceCategory map(ResultSet rs) throws SQLException {
        return new MaintenanceCategory(rs.getInt("category_id"),
                rs.getString("category_name"), rs.getString("description"));
    }
}
