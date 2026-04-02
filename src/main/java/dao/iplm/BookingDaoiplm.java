package dao.iplm;

import dao.BookingDao;
import model.Booking;
import util.DBUtility;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDaoiplm implements BookingDao {

    @Override
    public boolean createBooking(Booking b) {
        String sql = """
                INSERT INTO bookings (room_id, start_time, end_time, attendees, status, employee_id, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, b.getRoomId());
            ps.setTimestamp(2, Timestamp.valueOf(b.getStartTime()));
            ps.setTimestamp(3, Timestamp.valueOf(b.getEndTime()));
            ps.setInt(4, b.getAttendees() != null ? b.getAttendees() : 0);
            ps.setString(5, "pending");
            ps.setInt(6, b.getEmployeeId());
            ps.setString(7, b.getNotes() != null ? b.getNotes() : "");

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi tạo booking: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean isTimeConflict(int roomId, LocalDateTime start, LocalDateTime end) {
        String sql = """
            SELECT COUNT(*) FROM bookings 
            WHERE room_id = ? 
            AND deleted_at IS NULL 
            AND status != 'cancelled'
            AND (start_time < ? AND end_time > ?)
            """;

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi check trùng lịch: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<Booking> getBookingsByEmployee(int employeeId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE employee_id = ? AND deleted_at IS NULL";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapToBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi lấy booking: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Booking> getPendingBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status = 'pending' AND deleted_at IS NULL";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapToBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi lấy pending booking: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE deleted_at IS NULL";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapToBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi lấy tất cả booking: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean cancelBooking(int id) {
        String sql = "UPDATE bookings SET status = 'cancelled', deleted_at = NOW() WHERE id = ?";
        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi hủy booking: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateBookingStatus(int id, String status) {
        String sql = "UPDATE bookings SET status = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Lỗi update status: " + e.getMessage());
            return false;
        }
    }

    private Booking mapToBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setRoomId(rs.getInt("room_id"));
        b.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        b.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        b.setAttendees(rs.getInt("attendees"));
        b.setStatus(rs.getString("status"));
        b.setEmployeeId(rs.getInt("employee_id"));
        b.setSupportStaffId(rs.getInt("support_staff_id"));
        b.setNotes(rs.getString("notes"));
        return b;
    }

    @Override
    public boolean updatePreparationStatus(int bookingId, String preparationStatus, String notes, int supportStaffId) {
        String sql = """
                UPDATE bookings 
                SET status = ?, 
                    notes = CONCAT(COALESCE(notes, ''), ' | ', ?),
                    support_staff_id = ?,
                    updated_at = NOW()
                WHERE id = ? AND deleted_at IS NULL
                """;

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, preparationStatus);
            ps.setString(2, notes != null ? notes : "Cập nhật trạng thái");
            ps.setInt(3, supportStaffId);
            ps.setInt(4, bookingId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Đã cập nhật trạng thái chuẩn bị: " + preparationStatus);
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi cập nhật trạng thái chuẩn bị: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public List<Booking> getBookingsBySupportStaff(int supportStaffId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE support_staff_id = ? AND deleted_at IS NULL";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, supportStaffId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapToBooking(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi lấy booking theo support staff: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean assignSupportStaff(int bookingId, int supportStaffId) {
        String sql = """
            UPDATE bookings 
            SET support_staff_id = ?, 
                updated_at = NOW()
            WHERE id = ? AND deleted_at IS NULL
            """;

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, supportStaffId);
            ps.setInt(2, bookingId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Đã phân công staff ID " + supportStaffId + " cho booking ID " + bookingId);
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi phân công staff: " + e.getMessage());
        }
        return false;
    }

    @Override
    public Booking getBookingById(int id) {
        String sql = "SELECT * FROM bookings WHERE id = ? AND deleted_at IS NULL";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Booking b = new Booking();
                b.setId(rs.getInt("id"));
                b.setRoomId(rs.getInt("room_id"));
                b.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                b.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                b.setAttendees(rs.getInt("attendees"));
                b.setStatus(rs.getString("status"));
                b.setEmployeeId(rs.getInt("employee_id"));
                b.setSupportStaffId(rs.getInt("support_staff_id"));
                b.setNotes(rs.getString("notes"));
                return b;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi lấy booking theo ID: " + e.getMessage());
        }
        return null;
    }
}