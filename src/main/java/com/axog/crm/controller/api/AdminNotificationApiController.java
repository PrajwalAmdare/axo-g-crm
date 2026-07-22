package com.axog.crm.controller.api;

import com.axog.crm.entity.AdminNotification;
import com.axog.crm.service.AdminNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/notifications")
public class AdminNotificationApiController {

    @Autowired
    private AdminNotificationService service;

    @GetMapping("/unread")
    public ResponseEntity<Map<String, Object>> getUnread() {
        List<AdminNotification> unread = service.getUnreadNotifications();
        long count = service.getUnreadCount();
        
        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        response.put("notifications", unread);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/mark-read")
    public ResponseEntity<String> markAsRead(@PathVariable Long id) {
        service.markAsRead(id);
        return ResponseEntity.ok("Marked as read");
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<String> markAllAsRead() {
        service.markAllAsRead();
        return ResponseEntity.ok("All marked as read");
    }

    @GetMapping("/create-test")
    public ResponseEntity<String> createTestNotification() {
        service.createNotification("Test Notification", "This is a test notification generated to check the bell icon functionality.", "/admin/dashboard");
        return ResponseEntity.ok("Test notification created successfully! Please click the back button or refresh your dashboard to see the bell icon badge.");
    }
}
