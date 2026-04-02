package service;

import dao.BookingServiceDao;
import dao.iplm.BookingServiceDaoiplm;
import model.Booking;
import model.BookingService;
import model.Service;

import java.math.BigDecimal;
import java.util.List;

public class BookingServiceService {

    private final BookingServiceDao bookingServiceDao = new BookingServiceDaoiplm();
    private final ServiceService serviceService = new ServiceService();
    private final service.BookingService bookingService = new service.BookingService();

    public boolean addServiceToBooking(int bookingId, int serviceId, int quantity) {
        // Kiểm tra booking tồn tại
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) {
            System.out.println("Booking không tồn tại!");
            return false;
        }

        // Kiểm tra booking đã được duyệt chưa
        if (!"approved".equals(booking.getStatus()) && !"pending".equals(booking.getStatus())) {
            System.out.println("Chỉ có thể thêm dịch vụ cho booking đang chờ duyệt hoặc đã duyệt!");
            return false;
        }

        // Kiểm tra dịch vụ tồn tại
        Service service = serviceService.getServiceById(serviceId);
        if (service == null) {
            System.out.println("Dịch vụ không tồn tại!");
            return false;
        }

        // Kiểm tra số lượng hợp lệ
        if (quantity <= 0) {
            System.out.println("Số lượng phải lớn hơn 0!");
            return false;
        }

        // Kiểm tra đã có dịch vụ này chưa
        if (bookingServiceDao.hasService(bookingId, serviceId)) {
            System.out.println("Dịch vụ này đã được thêm vào booking!");
            return false;
        }

        BookingService bs = new BookingService();
        bs.setBookingId(bookingId);
        bs.setServiceId(serviceId);
        bs.setQuantity(quantity);

        boolean success = bookingServiceDao.addServiceToBooking(bs);
        if (success) {
            System.out.println("Đã thêm dịch vụ '" + service.getServiceName() + "' vào booking ID " + bookingId);
        }
        return success;
    }

    public boolean removeServiceFromBooking(int bookingServiceId) {
        return bookingServiceDao.removeServiceFromBooking(bookingServiceId);
    }

    public List<BookingService> getServicesByBooking(int bookingId) {
        return bookingServiceDao.getServicesByBooking(bookingId);
    }

    public boolean updateServiceQuantity(int bookingServiceId, int quantity) {
        if (quantity <= 0) {
            System.out.println("Số lượng phải lớn hơn 0!");
            return false;
        }
        return bookingServiceDao.updateServiceQuantity(bookingServiceId, quantity);
    }

    public void printBookingServices(int bookingId) {
        List<BookingService> services = getServicesByBooking(bookingId);
        if (services.isEmpty()) {
            System.out.println("Booking này chưa có dịch vụ nào.");
            return;
        }

        System.out.println("\n--- DANH SÁCH DỊCH VỤ CỦA BOOKING ID " + bookingId + " ---");
        System.out.println("-".repeat(95));
        System.out.printf("%-5s %-25s %-10s %-20s %-20s\n",
                "ID", "Tên dịch vụ", "Số lượng", "Đơn giá", "Thành tiền");
        System.out.println("-".repeat(95));

        BigDecimal total = BigDecimal.ZERO;
        for (BookingService bs : services) {
            String serviceName = bs.getServiceName() != null ? bs.getServiceName() : "Không xác định";
            String unitPrice = bs.getUnitPrice() != null ? String.format("%,.0f", bs.getUnitPrice()) : "0";
            String totalPrice = String.format("%,.0f", bs.getTotalPrice());

            System.out.printf("%-5d %-25s %-10d %-20s %-20s\n",
                    bs.getBookingServiceId(),
                    serviceName,
                    bs.getQuantity(),
                    unitPrice + " VND",
                    totalPrice + " VND");

            total = total.add(bs.getTotalPrice());
        }
        System.out.println("-".repeat(95));
        System.out.printf("TỔNG CỘNG: %,15.0f VND\n", total);
        System.out.println("-".repeat(95));
    }
}