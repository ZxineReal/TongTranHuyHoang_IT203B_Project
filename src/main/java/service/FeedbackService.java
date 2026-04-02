package service;

import dao.FeedbackDao;
import dao.iplm.FeedbackDaoiplm;
import model.Feedback;

import java.util.List;

public class FeedbackService {

    private final FeedbackDao feedbackDao = new FeedbackDaoiplm();

    public boolean addFeedback(Feedback feedback) {
        if (feedbackDao.hasFeedback(feedback.getBookingId(), feedback.getEmployeeId())) {
            System.out.println("Bạn đã đánh giá booking này rồi! Mỗi booking chỉ được đánh giá một lần.");
            return false;
        }

        if (feedback.getRoomRating() < 1 || feedback.getRoomRating() > 5 ||
                feedback.getEquipmentRating() < 1 || feedback.getEquipmentRating() > 5 ||
                feedback.getServiceRating() < 1 || feedback.getServiceRating() > 5) {
            System.out.println("Điểm đánh giá phải từ 1 đến 5!");
            return false;
        }

        boolean success = feedbackDao.addFeedback(feedback);
        if (success) {
            System.out.println("Cảm ơn bạn đã đánh giá! Đánh giá của bạn đã được ghi nhận.");
        }
        return success;
    }

    public List<Feedback> getFeedbackByBooking(int bookingId) {
        return feedbackDao.getFeedbackByBooking(bookingId);
    }

    public boolean hasFeedback(int bookingId, int employeeId) {
        return feedbackDao.hasFeedback(bookingId, employeeId);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackDao.getAllFeedback();
    }
}