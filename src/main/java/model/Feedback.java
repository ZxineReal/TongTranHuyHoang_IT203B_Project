package model;

import java.time.LocalDateTime;

public class Feedback {
    private int feedbackId;
    private int bookingId;
    private int employeeId;
    private int roomRating;
    private int equipmentRating;
    private int serviceRating;
    private String comment;
    private LocalDateTime createdAt;

    public Feedback() {}

    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public int getRoomRating() { return roomRating; }
    public void setRoomRating(int roomRating) { this.roomRating = roomRating; }

    public int getEquipmentRating() { return equipmentRating; }
    public void setEquipmentRating(int equipmentRating) { this.equipmentRating = equipmentRating; }

    public int getServiceRating() { return serviceRating; }
    public void setServiceRating(int serviceRating) { this.serviceRating = serviceRating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void displayInfo() {
        System.out.println("Đánh giá Booking ID " + bookingId);
        System.out.println("Phòng: " + roomRating + "/5 | Thiết bị: " + equipmentRating + "/5 | Dịch vụ: " + serviceRating + "/5");
        if (comment != null && !comment.isEmpty()) {
            System.out.println("Nhận xét: " + comment);
        }
    }
}