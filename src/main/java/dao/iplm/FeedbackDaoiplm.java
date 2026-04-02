package dao.iplm;

import dao.FeedbackDao;
import model.Feedback;
import util.DBUtility;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDaoiplm implements FeedbackDao {

    @Override
    public boolean addFeedback(Feedback feedback) {
        String checkBookingSql = "SELECT status, end_time FROM bookings WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkBookingSql)) {
            checkPs.setInt(1, feedback.getBookingId());
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Booking không tồn tại!");
                return false;
            }

            String status = rs.getString("status");
            LocalDateTime endTime = rs.getTimestamp("end_time").toLocalDateTime();

            if (!"approved".equals(status) && !"completed".equals(status)) {
                System.out.println("Chỉ có thể đánh giá booking đã được duyệt!");
                return false;
            }

            if (endTime.isAfter(LocalDateTime.now())) {
                System.out.println("Chỉ có thể đánh giá sau khi cuộc họp kết thúc!");
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        String sql = "INSERT INTO feedback (booking_id, user_id, room_rating, equipment_rating, service_rating, comment) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, feedback.getBookingId());
            ps.setInt(2, feedback.getEmployeeId());
            ps.setInt(3, feedback.getRoomRating());
            ps.setInt(4, feedback.getEquipmentRating());
            ps.setInt(5, feedback.getServiceRating());
            ps.setString(6, feedback.getComment());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hasFeedback(int bookingId, int employeeId) {
        String sql = "SELECT COUNT(*) FROM feedback WHERE booking_id = ? AND user_id = ?";
        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, employeeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Lỗi kiểm tra feedback: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<Feedback> getFeedbackByBooking(int bookingId) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE booking_id = ?";
        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Feedback f = new Feedback();
                f.setFeedbackId(rs.getInt("id"));
                f.setBookingId(rs.getInt("booking_id"));
                f.setEmployeeId(rs.getInt("user_id"));
                f.setRoomRating(rs.getInt("room_rating"));
                f.setEquipmentRating(rs.getInt("equipment_rating"));
                f.setServiceRating(rs.getInt("service_rating"));
                f.setComment(rs.getString("comment"));
                list.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Feedback> getAllFeedback() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback";
        try (Connection conn = DBUtility.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Feedback f = new Feedback();
                f.setFeedbackId(rs.getInt("id"));
                f.setBookingId(rs.getInt("booking_id"));
                f.setEmployeeId(rs.getInt("user_id"));
                f.setRoomRating(rs.getInt("room_rating"));
                f.setEquipmentRating(rs.getInt("equipment_rating"));
                f.setServiceRating(rs.getInt("service_rating"));
                f.setComment(rs.getString("comment"));
                list.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}