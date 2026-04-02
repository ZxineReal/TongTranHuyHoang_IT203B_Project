package dao;

import model.Notification;
import java.util.List;

public interface NotificationDao {
    boolean addNotification(Notification notification);
    List<Notification> getUnreadNotifications(int userId);
    List<Notification> getAllNotifications(int userId);
    boolean markAsRead(int notificationId);
    boolean markAllAsRead(int userId);
}