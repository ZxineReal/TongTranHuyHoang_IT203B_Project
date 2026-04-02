package service;

import dao.BookingDao;
import dao.iplm.BookingDaoiplm;
import model.Booking;
import model.Room;

import java.time.LocalDateTime;
import java.util.List;

public class BookingService {

    private final BookingDao bookingDao = new BookingDaoiplm();
    private final RoomService roomService = new RoomService();

    public boolean createBooking(Booking booking) {
        if (booking == null) {
            System.out.println("Thông tin booking không hợp lệ!");
            return false;
        }

        if (booking.getStartTime() == null || booking.getEndTime() == null) {
            System.out.println("Thời gian bắt đầu và kết thúc không được để trống!");
            return false;
        }

        if (booking.getStartTime().isAfter(booking.getEndTime())) {
            System.out.println("Thời gian kết thúc phải sau thời gian bắt đầu!");
            return false;
        }

        Room room = roomService.getRoomById(booking.getRoomId());
        if (room == null) {
            System.out.println("Phòng không tồn tại!");
            return false;
        }

        if (booking.getAttendees() != null && booking.getAttendees() > room.getCapacity()) {
            System.out.println("Số người tham gia vượt quá sức chứa phòng (" + room.getCapacity() + ")!");
            return false;
        }

        if (bookingDao.isTimeConflict(booking.getRoomId(), booking.getStartTime(), booking.getEndTime())) {
            System.out.println("Phòng đã bị đặt vào thời gian này!");
            return false;
        }

        booking.setStatus("pending");

        boolean success = bookingDao.createBooking(booking);
        if (success) {
            System.out.println("Đặt phòng thành công! Trạng thái: PENDING (Chờ Admin duyệt)");
        }
        return success;
    }

    public List<Booking> getMyBookings(int employeeId) {
        return bookingDao.getBookingsByEmployee(employeeId);
    }

    public boolean cancel(int bookingId) {
        return bookingDao.cancelBooking(bookingId);
    }

    public List<Booking> getPendingBookings() {
        return bookingDao.getPendingBookings();
    }

    public List<Booking> getAllBookings() {
        return bookingDao.getAllBookings();
    }

    public boolean approve(int bookingId) {
        boolean success = bookingDao.updateBookingStatus(bookingId, "approved");
        if (success) {
            Booking b = bookingDao.getBookingById(bookingId);
            if (b != null) {
                NotificationService.addNotification(b.getEmployeeId(),
                        "Booking ID " + bookingId + " của bạn đã được Admin DUYỆT.");
            }
        }
        return success;
    }

    public boolean reject(int bookingId) {
        return bookingDao.updateBookingStatus(bookingId, "rejected");
    }

    public boolean updatePreparationStatus(int bookingId, String preparationStatus, String notes, int supportStaffId) {
        return bookingDao.updatePreparationStatus(bookingId, preparationStatus, notes, supportStaffId);
    }

    public List<Booking> getBookingsBySupportStaff(int supportStaffId) {
        return bookingDao.getBookingsBySupportStaff(supportStaffId);
    }

    public boolean assignSupportStaff(int bookingId, int supportStaffId) {
        boolean success = bookingDao.assignSupportStaff(bookingId, supportStaffId);
        if (success) {
            NotificationService.addNotification(supportStaffId,
                    "Bạn được phân công chuẩn bị cho Booking ID " + bookingId);
        }
        return success;
    }

    public boolean isTimeConflict(int roomId, LocalDateTime start, LocalDateTime end) {
        return bookingDao.isTimeConflict(roomId, start, end);
    }

    public Booking getBookingById(int id) {
        return bookingDao.getBookingById(id);
    }

    public boolean updateBookingStatus(int id, String status) {
        return bookingDao.updateBookingStatus(id, status);
    }
}