package dao;

import model.Feedback;
import java.util.List;

public interface FeedbackDao {
    boolean addFeedback(Feedback feedback);
    boolean hasFeedback(int bookingId, int employeeId);
    List<Feedback> getFeedbackByBooking(int bookingId);
    List<Feedback> getAllFeedback();

}