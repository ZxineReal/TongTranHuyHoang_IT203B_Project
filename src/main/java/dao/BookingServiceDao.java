package dao;

import model.BookingService;
import java.util.List;

public interface BookingServiceDao {
    boolean addServiceToBooking(BookingService bookingService);
    boolean removeServiceFromBooking(int bookingServiceId);
    List<BookingService> getServicesByBooking(int bookingId);
    boolean hasService(int bookingId, int serviceId);
    boolean updateServiceQuantity(int bookingServiceId, int quantity);
}