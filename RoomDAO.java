import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {
    public void insert(Room r) throws SQLException {
        String sql = "INSERT INTO rooms (room_number, block_name, floor_number, capacity) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getRoomNumber());
            ps.setString(2, r.getBlockName());
            ps.setInt(3, r.getFloorNumber());
            ps.setInt(4, r.getCapacity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setRoomId(keys.getInt(1));
            }
        }
    }

    public Room findById(int id) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Room> findAll() throws SQLException {
        List<Room> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM rooms ORDER BY room_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Room map(ResultSet rs) throws SQLException {
        return new Room(rs.getInt("room_id"), rs.getString("room_number"),
                rs.getString("block_name"), rs.getInt("floor_number"), rs.getInt("capacity"));
    }
}
