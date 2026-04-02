package model;

import java.time.LocalDateTime;

public class Notification {
    private int notiId;
    private int userId;
    private String content;
    private boolean isRead;
    private LocalDateTime createdAt;

    public Notification() {
        this.isRead = false;
    }

    public Notification(int notiId, int userId, String content) {
        this.notiId = notiId;
        this.userId = userId;
        this.content = content;
        this.isRead = false;
    }

    public int getNotiId() { return notiId; }
    public void setNotiId(int notiId) { this.notiId = notiId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void displayInfo() {
        String status = isRead ? "[Đã đọc]" : "[Mới]";
        System.out.println(status + " " + content);
    }
}