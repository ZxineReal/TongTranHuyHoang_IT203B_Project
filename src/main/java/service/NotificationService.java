package service;

import dao.NotificationDao;
import dao.iplm.NotificationDaoiplm;
import model.Notification;

import java.util.List;

public class NotificationService {

    private static final NotificationDao notificationDao = new NotificationDaoiplm();

    public static void addNotification(int userId, String content) {
        Notification noti = new Notification();
        noti.setUserId(userId);
        noti.setContent(content);
        noti.setRead(false);
        noti.setCreatedAt(java.time.LocalDateTime.now());
        notificationDao.addNotification(noti);
    }

    public static List<Notification> getUnreadNotifications(int userId) {
        return notificationDao.getUnreadNotifications(userId);
    }

    public static List<Notification> getAllNotifications(int userId) {
        return notificationDao.getAllNotifications(userId);
    }

    public static void markAllAsRead(int userId) {
        notificationDao.markAllAsRead(userId);
    }

    public static void showNotifications(int userId) {
        List<Notification> list = getUnreadNotifications(userId);
        if (list.isEmpty()) {
            System.out.println("Không có thông báo mới.");
            return;
        }

        System.out.println("\n" + "=".repeat(60));
        System.out.println("                   THÔNG BÁO MỚI");
        System.out.println("=".repeat(60));

        for (Notification n : list) {
            n.displayInfo();
        }

        markAllAsRead(userId);
    }
}