package com.library.service;

import com.library.dao.NotificationDao;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Notification;

import java.util.List;

/** Thong bao cho nguoi dung. */
public class NotificationService {

    private final NotificationDao notificationDao;

    public NotificationService() {
        this.notificationDao = new NotificationDao();
    }

    public NotificationService(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    public List<Notification> listForUser(int userId, boolean unreadOnly) {
        return notificationDao.findByUser(userId, unreadOnly);
    }

    public void markRead(int id, int userId) {
        if (!notificationDao.markRead(id, userId)) {
            throw new NotFoundException("Khong tim thay thong bao id=" + id + " cua nguoi dung");
        }
    }

    public int countUnread(int userId) {
        return notificationDao.countUnread(userId);
    }

    public void notify(int userId, String title, String message, String type, Integer relatedId) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Tieu de thong bao khong duoc trong");
        }
        if (message == null || message.isBlank()) {
            throw new ValidationException("Noi dung thong bao khong duoc trong");
        }
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type == null ? "INFO" : type);
        n.setRead(false);
        n.setRelatedId(relatedId);
        notificationDao.insert(n);
    }
}
