package dao.iplm;

import dao.BookingServiceDao;
import model.BookingService;
import util.DBUtility;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingServiceDaoiplm implements BookingServiceDao {

    @Override
    public boolean addServiceToBooking(BookingService bookingService) {
        String sql = "INSERT INTO booking_service (booking_id, service_id, quantity) VALUES (?, ?, ?)";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, bookingService.getBookingId());
            ps.setInt(2, bookingService.getServiceId());
            ps.setInt(3, bookingService.getQuantity());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    bookingService.setBookingServiceId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean removeServiceFromBooking(int bookingServiceId) {
        String sql = "DELETE FROM booking_service WHERE id = ?";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingServiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<BookingService> getServicesByBooking(int bookingId) {
        List<BookingService> list = new ArrayList<>();
        String sql = "SELECT bs.*, s.service_name, s.unit_price FROM booking_service bs " +
                "JOIN services s ON bs.service_id = s.id " +
                "WHERE bs.booking_id = ? AND (s.is_deleted = 0 OR s.is_deleted IS NULL)";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                BookingService bs = new BookingService();
                bs.setBookingServiceId(rs.getInt("id"));
                bs.setBookingId(rs.getInt("booking_id"));
                bs.setServiceId(rs.getInt("service_id"));
                bs.setQuantity(rs.getInt("quantity"));
                bs.setServiceName(rs.getString("service_name"));
                bs.setUnitPrice(rs.getBigDecimal("unit_price"));

                Timestamp created = rs.getTimestamp("created_at");
                if (created != null) {
                    bs.setCreatedAt(created.toLocalDateTime());
                }

                list.add(bs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean hasService(int bookingId, int serviceId) {
        String sql = "SELECT COUNT(*) FROM booking_service WHERE booking_id = ? AND service_id = ?";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, serviceId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updateServiceQuantity(int bookingServiceId, int quantity) {
        String sql = "UPDATE booking_service SET quantity = ? WHERE id = ?";

        try (Connection conn = DBUtility.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, bookingServiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}