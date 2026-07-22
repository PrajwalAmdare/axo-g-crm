package com.axog.crm.service;

import com.axog.crm.entity.AdminNotification;
import com.axog.crm.repository.AdminNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminNotificationService {

    @Autowired
    private AdminNotificationRepository repo;

    @Transactional
    public AdminNotification createNotification(String title, String message, String linkUrl) {
        AdminNotification notification = new AdminNotification();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setLinkUrl(linkUrl);
        return repo.save(notification);
    }

    public List<AdminNotification> getUnreadNotifications() {
        return repo.findByIsReadOrderByCreatedAtDesc(false);
    }

    public long getUnreadCount() {
        return repo.countByIsRead(false);
    }

    @Transactional
    public void markAsRead(Long id) {
        repo.findById(id).ifPresent(notification -> {
            notification.setIsRead(true);
            repo.save(notification);
        });
    }

    @Transactional
    public void markAllAsRead() {
        List<AdminNotification> unread = repo.findByIsReadOrderByCreatedAtDesc(false);
        unread.forEach(n -> n.setIsRead(true));
        repo.saveAll(unread);
    }
}
