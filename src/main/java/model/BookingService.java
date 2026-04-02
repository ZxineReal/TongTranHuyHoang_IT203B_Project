package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookingService {
    private int bookingServiceId;
    private int bookingId;
    private int serviceId;
    private int quantity;
    private LocalDateTime createdAt;
    private String serviceName;
    private BigDecimal unitPrice;

    public BookingService() {
    }

    public BookingService(int bookingServiceId, int bookingId, int serviceId, int quantity) {
        this.bookingServiceId = bookingServiceId;
        this.bookingId = bookingId;
        this.serviceId = serviceId;
        this.quantity = quantity;
    }

    public int getBookingServiceId() {
        return bookingServiceId;
    }

    public void setBookingServiceId(int bookingServiceId) {
        this.bookingServiceId = bookingServiceId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        if (unitPrice == null) return BigDecimal.ZERO;
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public void displayInfo() {
        String name = (serviceName != null) ? serviceName : "Không xác định";
        String price = (unitPrice != null) ? String.format("%,.0f", unitPrice) : "0";
        String total = String.format("%,.0f", getTotalPrice());

        System.out.printf("| ID: %-5d | Dịch vụ: %-20s | Số lượng: %-5d | Đơn giá: %-12s | Thành tiền: %-12s\n",
                bookingServiceId, name, quantity, price + " VND", total + " VND");
    }
}