package dao.iplm;

import dao.RoomDao;
import model.Room;
import util.DBUtility;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RoomDaoiplm implements RoomDao {

    private final DBUtility dbUtility = DBUtility.getInstance();

    @Override
    public List<Room> getAllActiveRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE is_active = true AND is_deleted = 0";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }

        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách phòng: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }

    @Override
    public List<Room> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime) {
        List<Room> rooms = new ArrayList<>();
        // Lấy tất cả phòng active, sau đó loại trừ những phòng bị trùng lịch
        String sql = """
                SELECT r.* FROM rooms r
                WHERE r.is_active = true AND r.is_deleted = 0
                AND NOT EXISTS (
                    SELECT 1 FROM bookings b
                    WHERE b.room_id = r.id
                    AND b.deleted_at IS NULL
                    AND b.status NOT IN ('cancelled', 'rejected')
                    AND (b.start_time < ? AND b.end_time > ?)
                )
                """;

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTimestamp(1, Timestamp.valueOf(endTime));
            pstmt.setTimestamp(2, Timestamp.valueOf(startTime));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi lấy danh sách phòng trống: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }

    @Override
    public Room getRoomById(int id) {
        String sql = "SELECT * FROM rooms WHERE id = ? AND is_deleted = 0";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi lấy phòng theo ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean addRoom(Room room) {
        String sql = "INSERT INTO rooms (room_name, capacity, location, description, is_active, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, room.getRoomName());
            pstmt.setInt(2, room.getCapacity());
            pstmt.setString(3, room.getLocation());
            pstmt.setString(4, room.getDescription());
            pstmt.setBoolean(5, room.getActive() != null ? room.getActive() : true);
            pstmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi thêm phòng: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateRoom(Room room) {
        String sql = "UPDATE rooms SET room_name = ?, capacity = ?, location = ?, description = ?, " +
                "is_active = ?, updated_at = ? WHERE id = ? AND is_deleted = 0";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, room.getRoomName());
            pstmt.setInt(2, room.getCapacity());
            pstmt.setString(3, room.getLocation());
            pstmt.setString(4, room.getDescription());
            pstmt.setBoolean(5, room.getActive() != null ? room.getActive() : true);
            pstmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(7, room.getId());

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật phòng: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean softDeleteRoom(int id) {
        String sql = "UPDATE rooms SET is_deleted = 1, deleted_at = ? WHERE id = ? AND is_deleted = 0";

        try (Connection conn = dbUtility.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(2, id);

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi xóa mềm phòng: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getInt("id"));
        room.setRoomName(rs.getString("room_name"));
        room.setCapacity(rs.getInt("capacity"));
        room.setLocation(rs.getString("location"));
        room.setDescription(rs.getString("description"));
        room.setActive(rs.getBoolean("is_active"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) room.setCreatedAt(createdTs.toLocalDateTime());

        Timestamp deletedTs = rs.getTimestamp("deleted_at");
        if (deletedTs != null) room.setDeletedAt(deletedTs.toLocalDateTime());

        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) room.setUpdatedAt(updatedTs.toLocalDateTime());

        return room;
    }
}