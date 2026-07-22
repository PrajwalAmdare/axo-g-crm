package com.axog.crm.controller.admin;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.AdminNotification;
import com.axog.crm.entity.LeadMessage;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadMessageRepository;
import com.axog.crm.service.AdminNotificationService;
import com.axog.crm.service.LeadAssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Notification endpoints accessible via admin session (no JWT required).
 * These are consumed by the topbar JSP using session cookies.
 */
@RestController
@RequestMapping("/admin/notifications")
public class AdminNotificationController {

    @Autowired
    private AdminNotificationService service;

    @Autowired
    private com.axog.crm.repository.EmployeeRepository employeeRepo;

    @Autowired
    private LeadMessageRepository messageRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadAssignmentService assignmentService;

    // ── Admin Bell Notifications ──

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

    // ── Contractor Messages (for the rich notification dropdown) ──

    @GetMapping("/messages/unread")
    public ResponseEntity<?> getUnreadMessages() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "";
        com.axog.crm.entity.Employee emp = employeeRepo.findByUsername(username).orElse(null);

        if (emp == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }

        boolean allStates = emp.isSuperAdmin() || emp.getStateList().contains("ALL");
        boolean allDistricts = emp.isSuperAdmin() || emp.getDistrictList().contains("ALL");
        List<String> states = emp.getStateList().isEmpty() ? Collections.singletonList("NONE") : emp.getStateList();
        List<String> districts = emp.getDistrictList().isEmpty() ? Collections.singletonList("NONE") : emp.getDistrictList();

        List<LeadMessage> unread = messageRepo.findUnreadMessages(
                "CONTRACTOR", "SENT",
                allStates, states,
                allDistricts, districts
        );

        List<Map<String, Object>> data = unread.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("message", m.getMessage());
            map.put("leadId", m.getLead().getId());
            map.put("customerName", m.getLead().getCustomerName());
            map.put("createdAt", m.getCreatedAt());
            map.put("assignmentId", m.getAssignment() != null ? m.getAssignment().getId() : null);

            if ("CONTRACTOR".equals(m.getSenderType())) {
                if (m.getSenderId() != null) {
                    map.put("contractorId", m.getSenderId());
                    contractorRepo.findById(m.getSenderId()).ifPresent(c -> {
                        map.put("contractorName", c.getContractorName());
                        map.put("district", c.getDistrict());
                        map.put("state", c.getState());
                    });
                } else if (m.getAssignment() != null && m.getAssignment().getContractor() != null) {
                    Long cId = m.getAssignment().getContractor().getId();
                    map.put("contractorId", cId);
                    map.put("contractorName", m.getAssignment().getContractor().getContractorName());
                    map.put("district", m.getAssignment().getContractor().getDistrict());
                    map.put("state", m.getAssignment().getContractor().getState());
                } else {
                    map.put("contractorName", "Unknown");
                }
            } else {
                map.put("contractorName", "Unknown");
            }
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    @PutMapping("/messages/{messageId}/status")
    public ResponseEntity<?> updateMessageStatus(
            @PathVariable Long messageId,
            @RequestBody Map<String, String> body) {

        String newStatus = body.get("status");
        if (newStatus == null || newStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Status cannot be empty"));
        }

        LeadMessage msg = messageRepo.findById(messageId)
                .orElseThrow(() -> new com.axog.crm.exception.ResourceNotFoundException("Message", "id", messageId));

        msg.setStatus(newStatus);
        messageRepo.save(msg);

        return ResponseEntity.ok(ApiResponse.ok("Status updated", null));
    }
}
