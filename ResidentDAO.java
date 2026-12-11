import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResidentDAO {
    private static final String SELECT =
        "SELECT r.*, rm.room_number, rm.block_name, rm.floor_number, rm.capacity "
      + "FROM residents r JOIN rooms rm ON r.room_id = rm.room_id ";

    public void insert(Resident r) throws SQLException {
        String sql = "INSERT INTO residents (student_name, roll_number, room_id, contact_number) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getStudentName());
            ps.setString(2, r.getRollNumber());
            ps.setInt(3, r.getRoom().getRoomId());
            ps.setString(4, r.getContactNumber());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setResidentId(keys.getInt(1));
            }
        }
    }

    public Resident findById(int id) throws SQLException {
        return findOne(SELECT + "WHERE r.resident_id = ?", String.valueOf(id));
    }

    public Resident findByRollNumber(String roll) throws SQLException {
        return findOne(SELECT + "WHERE r.roll_number = ?", roll);
    }

    public List<Resident> findAll() throws SQLException {
        List<Resident> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY r.resident_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Resident findOne(String sql, String value) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Resident map(ResultSet rs) throws SQLException {
        Room room = new Room(rs.getInt("room_id"), rs.getString("room_number"),
                rs.getString("block_name"), rs.getInt("floor_number"), rs.getInt("capacity"));
        return new Resident(rs.getInt("resident_id"), rs.getString("student_name"),
                rs.getString("roll_number"), room, rs.getString("contact_number"));
    }
}
