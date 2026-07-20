package com.axog.crm.controller.api;

import org.springframework.security.access.prepost.PreAuthorize;
import com.axog.crm.dto.request.AssignLeadRequest;
import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.LeadStatusUpdateRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadMessage;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.LeadMessageRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.LeadAssignmentService;
import com.axog.crm.service.LeadService;
import com.axog.crm.service.SmartMatchingEngine;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/leads")
public class LeadApiController {


    @Autowired
    private LeadService leadService;

    @Autowired
    private LeadAssignmentService assignmentService;

    @Autowired
    private SmartMatchingEngine matchingEngine; // ✅ FIXED

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private com.axog.crm.repository.EmployeeRepository employeeRepo;

    @Autowired
    private LeadMessageRepository messageRepo;

    @Autowired
    private com.axog.crm.repository.ContractorRepository contractorRepo;

    @Autowired
    private com.axog.crm.service.PushNotificationService pushService;

    // ───────────── LIST LEADS ─────────────
    @GetMapping
    public ResponseEntity<ApiResponse<?>> list(
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String assignStatus,
            @RequestParam(defaultValue = "") String district,
            @RequestParam(defaultValue = "") String stateName,
            @RequestParam(defaultValue = "") String work,
            @RequestParam(required = false) Long assignedTo,
            @RequestParam(defaultValue = "") String fromDate,
            @RequestParam(defaultValue = "") String toDate,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(
                ApiResponse.ok("Success",
                        leadService.getLeads(status, assignStatus, district, stateName, work, assignedTo, fromDate, toDate, search, page, size)));
    }

    // ───────────── STATUS COUNTS ─────────────
    @GetMapping("/counts")
    public ResponseEntity<ApiResponse<?>> counts() {
        return ResponseEntity.ok(
                ApiResponse.ok("Success", leadService.getStatusCounts()));
    }

    // ───────────── GET SINGLE LEAD ─────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.ok("Success", leadService.getLeadById(id)));
    }

    // ───────────── CREATE LEAD ─────────────
    @PostMapping
    public ResponseEntity<ApiResponse<?>> create(
            @Valid @RequestBody LeadCreateRequest req) {

        return ResponseEntity.ok(
                ApiResponse.ok("Lead created", leadService.createLead(req)));
    }

    // ───────────── UPDATE LEAD ─────────────
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateLead(
            @PathVariable Long id,
            @RequestBody LeadCreateRequest req) {

        return ResponseEntity.ok(
                ApiResponse.ok("Lead updated",
                        leadService.updateLead(id, req)));
    }

    // ───────────── DELETE LEAD ─────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteLead(@PathVariable Long id) {
        leadService.deleteLead(id);
        return ResponseEntity.ok(
                ApiResponse.ok("Lead deleted successfully", null));
    }

    // ───────────── BULK DELETE LEADS ─────────────
    @DeleteMapping("/bulk")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteLeadsBulk(@RequestParam("ids") java.util.List<Long> ids) {
        for (Long id : ids) {
            leadService.deleteLead(id);
        }
        return ResponseEntity.ok(
                ApiResponse.ok("Leads deleted successfully", null));
    }

    // ───────────── UPDATE STATUS ─────────────
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<?>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody LeadStatusUpdateRequest req) {

        return ResponseEntity.ok(
                ApiResponse.ok("Status updated",
                        leadService.updateStatus(id, req)));
    }

    // ───────────── HISTORY ─────────────
    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<?>> history(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.ok("Success", leadService.getLeadHistory(id)));
    }

    // ───────────── ASSIGN LEAD ─────────────
    @PostMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<?>> assign(
            @PathVariable Long id,
            @Valid @RequestBody AssignLeadRequest req) {

        return ResponseEntity.ok(
                ApiResponse.ok("Lead assigned",
                        assignmentService.assignLead(id, req)));
    }

    // ───────────── MATCHED CONTRACTORS ─────────────
    @GetMapping("/{id}/contractors")
    public ResponseEntity<ApiResponse<?>> matchedContractors(
            @PathVariable Long id,
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(
                ApiResponse.ok("Success",
                        matchingEngine.getMatchedContractors(id, status)));
    }

    // ───────────── COMMUNICATION ─────────────
    @GetMapping("/{id}/messages")
    public ResponseEntity<ApiResponse<?>> getMessages(@PathVariable Long id) {
        java.util.List<LeadMessage> messages = messageRepo.findByLeadIdOrderByCreatedAtAsc(id);
        
        java.util.List<java.util.Map<String, Object>> data = messages.stream().map(m -> {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", m.getId());
            map.put("message", m.getMessage());
            map.put("senderType", m.getSenderType());
            map.put("createdAt", m.getCreatedAt());
            map.put("status", m.getStatus() != null ? m.getStatus() : "SENT");
            return map;
        }).collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<ApiResponse<?>> sendMessage(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        
        String messageText = body.get("message");
        if (messageText == null || messageText.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Message cannot be empty"));
        }

        Lead lead = leadRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));

        LeadMessage msg = new LeadMessage();
        msg.setLead(lead);
        msg.setSenderType("ADMIN");
        msg.setMessage(messageText);
        msg.setStatus("SENT");
        
        LeadMessage saved = messageRepo.save(msg);
        
        try {
            pushService.notifyNewChatMessage(lead, messageText);
        } catch (Exception e) {
            // Ignore push failure
        }
        
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("id", saved.getId());
        data.put("message", saved.getMessage());
        data.put("status", saved.getStatus());
        data.put("senderType", saved.getSenderType());
        data.put("createdAt", saved.getCreatedAt());

        return ResponseEntity.ok(ApiResponse.ok("Message sent", data));
    }

    @GetMapping("/messages/unread")
    public ResponseEntity<ApiResponse<?>> getUnreadMessages() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "";
        com.axog.crm.entity.Employee emp = employeeRepo.findByUsername(username).orElse(null);

        if (emp == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }

        boolean allStates = emp.isSuperAdmin() || emp.getStateList().contains("ALL");
        boolean allDistricts = emp.isSuperAdmin() || emp.getDistrictList().contains("ALL");
        java.util.List<String> states = emp.getStateList().isEmpty() ? java.util.Collections.singletonList("NONE") : emp.getStateList();
        java.util.List<String> districts = emp.getDistrictList().isEmpty() ? java.util.Collections.singletonList("NONE") : emp.getDistrictList();

        java.util.List<LeadMessage> unread = messageRepo.findUnreadMessages(
                "CONTRACTOR", "SENT", 
                allStates, states, 
                allDistricts, districts
        );

        java.util.List<java.util.Map<String, Object>> data = unread.stream().map(m -> {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", m.getId());
            map.put("message", m.getMessage());
            map.put("leadId", m.getLead().getId());
            map.put("customerName", m.getLead().getCustomerName());
            map.put("createdAt", m.getCreatedAt());

            if ("CONTRACTOR".equals(m.getSenderType())) {
                if (m.getSenderId() != null) {
                    map.put("contractorId", m.getSenderId());
                    contractorRepo.findById(m.getSenderId()).ifPresent(c -> {
                        map.put("contractorName", c.getContractorName());
                        map.put("district", c.getDistrict());
                        map.put("state", c.getState());
                    });
                } else {
                    java.util.List<com.axog.crm.dto.response.AssignmentResponse> assignments = assignmentService.getAssignmentsForLead(m.getLead().getId());
                    if (!assignments.isEmpty() && assignments.get(0).getContractorId() != null) {
                        Long cId = assignments.get(0).getContractorId();
                        map.put("contractorId", cId);
                        map.put("contractorName", assignments.get(0).getContractorName());
                        contractorRepo.findById(cId).ifPresent(c -> {
                            map.put("district", c.getDistrict());
                            map.put("state", c.getState());
                        });
                    } else {
                        map.put("contractorName", "Unknown");
                    }
                }
            } else {
                map.put("contractorName", "Unknown");
            }
            return map;
        }).collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    @PutMapping("/messages/{messageId}/status")
    public ResponseEntity<ApiResponse<?>> updateMessageStatus(
            @PathVariable Long messageId,
            @RequestBody Map<String, String> body) {
        
        String newStatus = body.get("status");
        if (newStatus == null || newStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Status cannot be empty"));
        }
        
        LeadMessage msg = messageRepo.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message", "id", messageId));
                
        msg.setStatus(newStatus);
        messageRepo.save(msg);
        
        return ResponseEntity.ok(ApiResponse.ok("Status updated", null));
    }

    // ───────────── ASSIGNMENT HISTORY ─────────────
    @GetMapping("/{id}/assignments")
    public ResponseEntity<ApiResponse<?>> getAssignments(@PathVariable Long id) {

        // Optional validation
        leadService.getLeadById(id); // throws if not found

        return ResponseEntity.ok(
                ApiResponse.ok(
                        "Assignment history fetched successfully",
                        assignmentService.getAssignmentsForLead(id)));
    }

// ───────────── RECALL ASSIGNMENT ─────────────
    @PutMapping("/assignments/{assignmentId}/recall")
    public ResponseEntity<ApiResponse<?>> recall(@PathVariable Long assignmentId) {

        assignmentService.recallAssignment(assignmentId);

        return ResponseEntity.ok(
                ApiResponse.ok("Assignment recalled", null));
    }

    // ───────────── UPDATE ASSIGNMENT PRIORITY ─────────────
    @PutMapping("/assignments/{assignmentId}/priority")
    public ResponseEntity<ApiResponse<?>> updatePriority(
            @PathVariable Long assignmentId,
            @RequestBody java.util.Map<String, Integer> body) {

        Integer priority = body.get("priority");
        if (priority == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Priority cannot be null"));
        }

        assignmentService.updateAssignmentPriority(assignmentId, priority);

        return ResponseEntity.ok(
                ApiResponse.ok("Priority updated successfully", null));
    }

    // ───────────── FOLLOW-UPS ─────────────
    @GetMapping("/follow-ups")
    public ResponseEntity<ApiResponse<?>> followUps(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Long adminId) {

        return ResponseEntity.ok(
                ApiResponse.ok("Success", leadService.getFollowUps(date, adminId)));
    }

    @GetMapping("/admins")
    public ResponseEntity<ApiResponse<?>> getAdmins() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "";
        com.axog.crm.entity.Employee currentEmp = employeeRepo.findByUsername(username).orElse(null);

        java.util.List<com.axog.crm.entity.Employee> admins;
        if (currentEmp != null && currentEmp.isSuperAdmin()) {
            admins = employeeRepo.findByRoleAndIsActiveTrue(com.axog.crm.enums.Role.ADMIN);
        } else if (currentEmp != null) {
            admins = java.util.Collections.singletonList(currentEmp);
        } else {
            admins = java.util.Collections.emptyList();
        }

        java.util.List<java.util.Map<String, Object>> adminList = admins.stream().map(e -> {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", e.getId());
            m.put("name", e.getName());
            return m;
        }).collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Success", adminList));
    }

    @GetMapping("/work-tracking")
    public ResponseEntity<ApiResponse<?>> workTracking(
            @RequestParam(required = false) String date) {

        return ResponseEntity.ok(
                ApiResponse.ok("Success", leadService.getWorkTracking(date)));
    }
}