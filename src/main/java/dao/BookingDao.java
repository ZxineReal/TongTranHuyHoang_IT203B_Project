package dao;

import model.Booking;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingDao {
    boolean createBooking(Booking booking);
    List<Booking> getBookingsByEmployee(int employeeId);
    boolean cancelBooking(int bookingId);
    boolean isTimeConflict(int roomId, LocalDateTime start, LocalDateTime end);
    List<Booking> getPendingBookings();
    List<Booking> getAllBookings();
    boolean updateBookingStatus(int id, String status);
    boolean updatePreparationStatus(int bookingId, String preparationStatus, String notes, int supportStaffId);
    List<Booking> getBookingsBySupportStaff(int supportStaffId);
    boolean assignSupportStaff(int bookingId, int supportStaffId);
    Booking getBookingById(int id);
}