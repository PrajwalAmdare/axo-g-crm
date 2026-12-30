package com.axog.crm.controller.api;

import com.axog.crm.dto.request.ContractorActionRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.FcmToken;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadMessage;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.exception.ForbiddenException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.FcmTokenRepository;
import com.axog.crm.repository.LeadMessageRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.SubscriptionPackageRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.security.JwtTokenProvider;
import com.axog.crm.service.ContractorService;
import com.axog.crm.service.ContractorNoteService;
import com.axog.crm.service.LeadAssignmentService;
import com.axog.crm.service.PaymentService;
import com.axog.crm.dto.request.ProfileEditSubmissionRequest;
import com.axog.crm.dto.response.ProfileEditRequestResponse;
import com.axog.crm.service.ProfileEditService;
import com.axog.crm.entity.ContractorNote;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * REST controller for the Flutter Contractor Mobile App.
 * All endpoints require a valid contractor JWT (role=CONTRACTOR).
 * Base path: /api/contractor
 */
@RestController
@RequestMapping("/api/contractor")
public class ContractorAppController {

    @Autowired
    private LeadAssignmentService assignmentService;

    @Autowired
    private LeadAssignmentRepository assignRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private FcmTokenRepository fcmTokenRepo;

    @Autowired
    private LeadMessageRepository messageRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private SubscriptionPackageRepository packageRepo;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private JwtTokenProvider jwtProvider;

    @Autowired
    private ContractorService contractorService;

    @Autowired
    private ContractorNoteService noteService;

    @Autowired
    private ProfileEditService profileEditService;

    // ─────────────────────────────────────────────────────────────────────────
    // Helper — extract contractor ID from JWT subject ("contractor_<id>")
    // ─────────────────────────────────────────────────────────────────────────
    private Long getContractorId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new RuntimeException("Unauthorized");
        String username = auth.getName();
        if (username != null && username.startsWith("contractor_")) {
            return Long.parseLong(username.substring("contractor_".length()));
        }
        throw new RuntimeException("Invalid token subject");
    }

    private Contractor getContractor() {
        Long id = getContractorId();
        return contractorRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", id));
    }

    private Contractor requirePaidSubscription(Contractor c) {
        if (!c.isSubscriptionActive()) {
            throw new ForbiddenException(
                    "Active subscription is required to access leads. Please complete payment or contact AXO-G support.");
        }
        return c;
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String msg, T data) {
        return ResponseEntity.ok(ApiResponse.ok(msg, data));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/profile
    // Returns the contractor's own profile (name, grade, subscription status)
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile() {
        Contractor c = getContractor();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", c.getId());
        data.put("name", c.getContractorName());
        data.put("firmName", c.getFirmName());
        data.put("mobile", c.getMobile());
        data.put("altMobile", c.getAltMobile());
        data.put("email", c.getEmail());
        data.put("grade", c.getEffectiveGradeString());
        data.put("gradeStars", c.getGrade());
        data.put("gradeLabel", c.getGradeLabel());
        data.put("pincode", c.getPincode());
        String cleanDist = com.axog.crm.util.AddressSanitizer.cleanDistrictName(c.getDistrict());
        data.put("district", cleanDist);
        data.put("state", c.getState());
        data.put("workCategories", c.getWorkCategories());
        data.put("workingPattern", c.getWorkingPattern());
        data.put("experienceYears", c.getExperienceYears());
        data.put("packagePlan", c.getPackagePlan());
        data.put("subscriptionActive", c.isSubscriptionActive());
        data.put("isPaid", c.isPaid());
        data.put("leadsOnHold", Boolean.TRUE.equals(c.getLeadsOnHold()));
        data.put("subscriptionStart", c.getSubscriptionStart());
        data.put("subscriptionExpiry", c.getSubscriptionExpiry());
        ContractorResponse liveMetrics = new ContractorResponse();
        liveMetrics.setId(c.getId());
        contractorService.populateLiveActiveMetrics(liveMetrics);

        data.put("totalLeadsSent", liveMetrics.getTotalLeadsSent());
        data.put("hotLeadsSent", liveMetrics.getHotLeadsSent());
        data.put("warmLeadsSent", liveMetrics.getWarmLeadsSent());
        data.put("coldLeadsSent", liveMetrics.getColdLeadsSent());
        data.put("interestedLeadsSent", liveMetrics.getInterestedLeadsSent());
        data.put("totalLeadsAccepted", liveMetrics.getTotalLeadsAccepted());
        data.put("totalFinals", liveMetrics.getTotalFinals());
        data.put("siteFinalCount", liveMetrics.getTotalFinals());
        data.put("siteFinalStatus", liveMetrics.getTotalFinals() != null && liveMetrics.getTotalFinals() >= 3
                ? "ELIGIBLE_FREE_5YEAR (" + liveMetrics.getTotalFinals() + " Finals)"
                : (liveMetrics.getTotalFinals() != null ? liveMetrics.getTotalFinals() : 0) + " Finals");
        data.put("interestedCount", liveMetrics.getTotalInterestedLeads());
        data.put("status", c.getStatus() == ContractorStatus.LAZY_PROFILE ? ContractorStatus.ACTIVE : c.getStatus());
        data.put("profileImage", c.getProfileImage());
        data.put("gstNumber", c.getGstNumber());
        data.put("homeAddress", com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getHomeAddress(), cleanDist));
        data.put("officeAddress", com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getOfficeAddress(), cleanDist));
        data.put("aadharImage", c.getAadharImage());
        data.put("aadharBackImage", c.getAadharBackImage());
        data.put("electricBillImage", c.getElectricBillImage());
        data.put("servicePincodes", c.getServicePincodes());
        data.put("serviceDistricts", com.axog.crm.util.AddressSanitizer.normalizeDistrictsList(c.getServiceDistricts()));
        data.put("area", com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getArea(), cleanDist));
        data.put("latitude", c.getLatitude());
        data.put("longitude", c.getLongitude());
        data.put("landmark", c.getLandmark());
        boolean isLazy = Boolean.TRUE.equals(c.getIsLazy()) || c.getStatus() == ContractorStatus.LAZY_PROFILE;
        data.put("isLazy", isLazy);
        data.put("lazyProfile", isLazy);
        data.put("isLazyProfile", isLazy);
        data.put("warningLevel", c.getWarningLevel());
        data.put("warningStatus", c.getWarningLevel() != null && c.getWarningLevel() > 0 ? ("Warning " + c.getWarningLevel()) : null);
        data.put("displayName", isLazy
                ? (c.getContractorName() != null ? c.getContractorName() : "") + " (Lazy Profile)"
                : c.getContractorName());

        ProfileEditRequestResponse pendingEdit = profileEditService.getPendingRequestForContractor(c.getId());
        data.put("hasPendingEdit", pendingEdit != null);
        data.put("pendingEditRequest", pendingEdit != null);
        data.put("pendingEdit", pendingEdit);
        return ok(data);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/profile/edit-request (plus legacy aliases)
    // Contractor submits profile changes for admin review (creates PENDING request)
    // Does NOT directly update the live profile.
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping(value = {"/profile/edit-request", "/profile/update", "/profile/edit", "/profile-edit"})
    public ResponseEntity<ApiResponse<ProfileEditRequestResponse>> updateProfile(
            @RequestBody Map<String, Object> body) {
        Contractor c = getContractor();

        ProfileEditSubmissionRequest req = new ProfileEditSubmissionRequest();
        if (body.containsKey("contractorName") && body.get("contractorName") != null) {
            req.setContractorName(String.valueOf(body.get("contractorName")));
        } else if (body.containsKey("name") && body.get("name") != null) {
            req.setContractorName(String.valueOf(body.get("name")));
        }
        if (body.containsKey("firmName") && body.get("firmName") != null) {
            req.setFirmName(String.valueOf(body.get("firmName")));
        }
        if (body.containsKey("mobile") && body.get("mobile") != null) {
            req.setMobile(String.valueOf(body.get("mobile")));
        }
        if (body.containsKey("altMobile") && body.get("altMobile") != null) {
            req.setAltMobile(String.valueOf(body.get("altMobile")));
        }
        if (body.containsKey("email") && body.get("email") != null) {
            req.setEmail(String.valueOf(body.get("email")));
        }
        if (body.containsKey("homeAddress") && body.get("homeAddress") != null) {
            req.setHomeAddress(String.valueOf(body.get("homeAddress")));
        }
        if (body.containsKey("officeAddress") && body.get("officeAddress") != null) {
            req.setOfficeAddress(String.valueOf(body.get("officeAddress")));
        }
        if (body.containsKey("area") && body.get("area") != null) {
            req.setArea(String.valueOf(body.get("area")));
        }
        if (body.containsKey("landmark") && body.get("landmark") != null) {
            req.setLandmark(String.valueOf(body.get("landmark")));
        }
        if (body.containsKey("pincode") && body.get("pincode") != null) {
            req.setPincode(String.valueOf(body.get("pincode")));
        }
        if (body.containsKey("district") && body.get("district") != null) {
            req.setDistrict(String.valueOf(body.get("district")));
        }
        if (body.containsKey("state") && body.get("state") != null) {
            req.setState(String.valueOf(body.get("state")));
        }
        if (body.containsKey("servicePincodes") && body.get("servicePincodes") != null) {
            req.setServicePincodes(String.valueOf(body.get("servicePincodes")));
        }
        if (body.containsKey("serviceDistricts") && body.get("serviceDistricts") != null) {
            req.setServiceDistricts(String.valueOf(body.get("serviceDistricts")));
        }
        if (body.containsKey("latitude") && body.get("latitude") != null) {
            try {
                req.setLatitude(new java.math.BigDecimal(String.valueOf(body.get("latitude")).trim()));
            } catch (Exception ignored) {}
        }
        if (body.containsKey("longitude") && body.get("longitude") != null) {
            try {
                req.setLongitude(new java.math.BigDecimal(String.valueOf(body.get("longitude")).trim()));
            } catch (Exception ignored) {}
        }
        if (body.containsKey("workCategories") && body.get("workCategories") != null) {
            req.setWorkCategories(String.valueOf(body.get("workCategories")));
        }
        if (body.containsKey("gstNumber") && body.get("gstNumber") != null) {
            req.setGstNumber(String.valueOf(body.get("gstNumber")));
        }
        if (body.containsKey("workingPattern") && body.get("workingPattern") != null) {
            req.setWorkingPattern(String.valueOf(body.get("workingPattern")));
        }
        if (body.containsKey("experienceYears") && body.get("experienceYears") != null) {
            try {
                req.setExperienceYears(Integer.parseInt(String.valueOf(body.get("experienceYears")).trim()));
            } catch (NumberFormatException ignored) {}
        }

        ProfileEditRequestResponse created = profileEditService.submitEditRequest(c.getId(), req);
        return ok("Profile edit request submitted for approval", created);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/profile/pending-edit
    // Check status of currently pending profile edit request
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping(value = {"/profile/pending-edit", "/profile-edit/status"})
    public ResponseEntity<ApiResponse<ProfileEditRequestResponse>> getPendingEdit() {
        Contractor c = getContractor();
        return ok("Pending edit status", profileEditService.getPendingRequestForContractor(c.getId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Upload contractor documents (Aadhar front/back, profile, bill)
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/documents")
    public ResponseEntity<ApiResponse<ContractorResponse>> uploadDocuments(
            @RequestParam(value = "aadharImage", required = false) org.springframework.web.multipart.MultipartFile aadhar,
            @RequestParam(value = "aadharBackImage", required = false) org.springframework.web.multipart.MultipartFile aadharBack,
            @RequestParam(value = "electricBillImage", required = false) org.springframework.web.multipart.MultipartFile bill,
            @RequestParam(value = "profileImage", required = false) org.springframework.web.multipart.MultipartFile profile) {
        Long contractorId = getContractorId();
        return ResponseEntity.ok(ApiResponse.ok("Documents uploaded successfully",
                contractorService.updateDocuments(contractorId, aadhar, aadharBack, bill, profile)));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/subscription
    // Returns subscription status with days remaining
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/subscription")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSubscriptionStatus() {
        Contractor c = getContractor();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("subscriptionActive", c.isSubscriptionActive());
        data.put("packagePlan", c.getPackagePlan());
        data.put("subscriptionStart", c.getSubscriptionStart());
        data.put("subscriptionExpiry", c.getSubscriptionExpiry());
        data.put("state", c.getState());
        data.put("district", c.getDistrict());

        long daysRemaining = 0;
        if (c.getSubscriptionExpiry() != null) {
            daysRemaining = ChronoUnit.DAYS.between(java.time.LocalDate.now(), c.getSubscriptionExpiry());
            if (daysRemaining < 0) daysRemaining = 0;
        }
        data.put("daysRemaining", daysRemaining);

        return ok(data);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/packages
    // Browse available subscription packages filtered by contractor's region
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/packages")
    public ResponseEntity<ApiResponse<Object>> getPackages() {
        Contractor c = getContractor();
        String state = c.getState() != null ? c.getState() : "";
        String district = c.getDistrict() != null ? c.getDistrict() : "";
        return ok(packageRepo.findPackagesByLocation(state, district));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/notes
    // Returns notes for the contractor's district
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/notes")
    public ResponseEntity<ApiResponse<List<ContractorNote>>> getNotes() {
        Contractor c = getContractor();
        return ok(noteService.getNotesForContractor(c));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/leads?page=0&size=500&status=ALL
    // Returns assignments (active + EXPIRED for Not Accepted) + server-side summary counts
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/leads")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getLeads(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "500") int size) {
        Contractor c = requirePaidSubscription(getContractor());
        List<AssignmentResponse> data = assignmentService.getContractorLeads(c.getId(), status, page, size);
        Map<String, Object> summary = assignmentService.getContractorLeadSummary(c.getId());
        return ResponseEntity.ok(ApiResponse.ok("Success", data, summary));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/leads/starred
    // Returns leads with active engagement (CALLED, MEETING_FIXED, VISIT_FIXED)
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/leads/starred")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getStarredLeads() {
        Contractor c = requirePaidSubscription(getContractor());
        return ok(assignmentService.getStarredLeads(c.getId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/leads/{assignmentId}
    // Returns single assigned lead details with distanceKm & marks viewed
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/leads/{assignmentId}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> getLeadDetail(@PathVariable Long assignmentId) {
        Contractor c = requirePaidSubscription(getContractor());
        return ok(assignmentService.getContractorLeadDetail(assignmentId, c.getId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/leads/{assignmentId}/open
    // Explicitly mark lead assignment as opened/viewed so Pending red counter decrements (Point #17)
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping(value = {"/leads/{assignmentId}/open", "/assignments/{assignmentId}/open"})
    public ResponseEntity<ApiResponse<AssignmentResponse>> openLead(@PathVariable Long assignmentId) {
        Contractor c = requirePaidSubscription(getContractor());
        return ok("Lead marked as viewed", assignmentService.openLead(assignmentId, c.getId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/assignments/{assignmentId}/messages
    // Get all messages for an assignment (contractor ↔ admin communication)
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/assignments/{assignmentId}/messages")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMessages(@PathVariable Long assignmentId) {
        Long contractorId = getContractorId();
        com.axog.crm.entity.LeadAssignment assignment = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("LeadAssignment", "id", assignmentId));
        
        if (!assignment.getContractor().getId().equals(contractorId)) {
            return ResponseEntity.status(403).body(ApiResponse.error("Access denied to this assignment"));
        }
        
        if (assignment.getStatus() != com.axog.crm.enums.AssignmentStatus.ACCEPTED) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Chat is only enabled after accepting the lead"));
        }

        List<LeadMessage> messages = messageRepo.findByAssignmentIdOrderByCreatedAtAsc(assignmentId);
        List<Map<String, Object>> data = messages.stream().map(m -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", m.getId());
            map.put("message", m.getMessage());
            map.put("senderType", m.getSenderType());
            map.put("createdAt", m.getCreatedAt());
            map.put("status", m.getStatus() != null ? m.getStatus() : "SENT");
            map.put("assignmentId", assignmentId);
            return map;
        }).collect(Collectors.toList());

        return ok(data);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/assignments/{assignmentId}/messages
    // Send a message to admin from contractor app
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/assignments/{assignmentId}/messages")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendMessage(
            @PathVariable Long assignmentId,
            @RequestBody Map<String, String> body) {
        Long contractorId = getContractorId();
        com.axog.crm.entity.LeadAssignment assignment = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("LeadAssignment", "id", assignmentId));
        
        if (!assignment.getContractor().getId().equals(contractorId)) {
            return ResponseEntity.status(403).body(ApiResponse.error("Access denied to this assignment"));
        }

        if (assignment.getStatus() != com.axog.crm.enums.AssignmentStatus.ACCEPTED) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Chat is only enabled after accepting the lead"));
        }

        String messageText = body.get("message");
        if (messageText == null || messageText.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Message cannot be empty"));
        }

        LeadMessage msg = new LeadMessage();
        msg.setLead(assignment.getLead());
        msg.setAssignment(assignment);
        msg.setSenderType("CONTRACTOR");
        msg.setSenderId(contractorId);
        msg.setMessage(messageText.trim());
        msg.setStatus("SENT");
        LeadMessage saved = messageRepo.save(msg);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", saved.getId());
        data.put("message", saved.getMessage());
        data.put("senderType", saved.getSenderType());
        data.put("status", saved.getStatus());
        data.put("createdAt", saved.getCreatedAt());
        data.put("assignmentId", assignmentId);
        return ok("Message sent", data);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/notifications/messages
    // Get all admin messages for contractor in-app notification bar
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/notifications/messages")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAdminNotifications() {
        Long contractorId = getContractorId();
        List<LeadMessage> messages = messageRepo.findAdminMessagesForContractor(contractorId);

        List<Map<String, Object>> data = messages.stream().map(m -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", m.getId());
            map.put("message", m.getMessage());
            map.put("leadId", m.getLead().getId());
            map.put("customerName", m.getLead().getCustomerName());
            map.put("senderType", m.getSenderType());
            map.put("status", m.getStatus() != null ? m.getStatus() : "SENT");
            map.put("createdAt", m.getCreatedAt());
            return map;
        }).collect(Collectors.toList());

        return ok(data);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PUT /api/contractor/notifications/messages/{messageId}/read
    // Mark an admin message as read by contractor
    // ─────────────────────────────────────────────────────────────────────────
    @PutMapping("/notifications/messages/{messageId}/read")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> markMessageRead(@PathVariable Long messageId) {
        Long contractorId = getContractorId();
        LeadMessage msg = messageRepo.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message", "id", messageId));

        boolean hasAccess = assignmentService.getAssignmentsForLead(msg.getLead().getId())
                .stream().anyMatch(a -> a.getContractorId() != null && a.getContractorId().equals(contractorId));
        if (!hasAccess) {
            return ResponseEntity.status(403).body(ApiResponse.error("Access denied"));
        }

        msg.setStatus("READ");
        messageRepo.save(msg);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", msg.getId());
        data.put("status", "READ");
        return ok("Message marked as read", data);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/leads/{assignmentId}/accept
    // Accept a lead (reveals the customer's phone number)
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/leads/{assignmentId}/accept")
    public ResponseEntity<ApiResponse<AssignmentResponse>> acceptLead(@PathVariable Long assignmentId) {
        Contractor c = requirePaidSubscription(getContractor());
        return ok("Lead accepted", assignmentService.acceptLead(assignmentId, c.getId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/leads/{assignmentId}/action
    // Record a contractor action: CALLED, MEETING_FIXED, VISIT_FIXED, NOT_INTERESTED, TOO_FAR
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/leads/{assignmentId}/action")
    public ResponseEntity<ApiResponse<AssignmentResponse>> contractorAction(
            @PathVariable Long assignmentId,
            @RequestBody ContractorActionRequest req) {
        Contractor c = requirePaidSubscription(getContractor());
        return ok("Action updated", assignmentService.contractorAction(assignmentId, c.getId(), req));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/leads/{assignmentId}/reject
    // Reject/decline a lead assignment
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/leads/{assignmentId}/reject")
    public ResponseEntity<ApiResponse<AssignmentResponse>> rejectLead(
            @PathVariable Long assignmentId,
            @RequestBody(required = false) Map<String, String> body) {
        Contractor c = requirePaidSubscription(getContractor());
        String reason = (body != null) ? body.getOrDefault("reason", "No reason provided") : "No reason provided";
        return ok("Lead rejected", assignmentService.rejectLead(assignmentId, c.getId(), reason));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/fcm-token
    // Register / refresh Firebase Cloud Messaging token for push notifications
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/fcm-token")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerFcmToken(
            @RequestBody Map<String, String> body) {
        Contractor c = getContractor();

        String token = body.get("token");
        String deviceId = body.getOrDefault("deviceId", "unknown");
        String deviceModel = body.getOrDefault("deviceModel", "Unknown device");

        if (token == null || token.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("FCM token is required"));
        }

        // Deactivate any tokens belonging to other contractors that match this device/token
        fcmTokenRepo.deactivateOtherContractorsTokens(token, deviceId, c.getId());

        // Upsert: update existing entry for this contractor + device, or create new
        FcmToken fcmToken = fcmTokenRepo.findByContractorIdAndDeviceId(c.getId(), deviceId)
                .orElse(new FcmToken());

        fcmToken.setContractor(c);
        fcmToken.setFcmToken(token);
        fcmToken.setDeviceId(deviceId);
        fcmToken.setDeviceModel(deviceModel);
        fcmToken.setIsActive(true);
        fcmTokenRepo.save(fcmToken);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("registered", true);
        data.put("deviceId", deviceId);
        return ok("FCM token registered", data);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/payment/create
    // Create a Razorpay order for a package purchase
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/payment/create")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPaymentOrder(@RequestBody Map<String, Object> body) {
        Long contractorId = getContractorId();
        try {
            Object packageIdObj = body.get("packageId");
            Object planObj = body.get("plan");
            Map<String, Object> result;
            if (packageIdObj != null) {
                Long packageId = Long.valueOf(packageIdObj.toString());
                result = paymentService.createOrderFromPackage(contractorId, packageId);
            } else if (planObj != null) {
                result = paymentService.createOrder(contractorId, planObj.toString());
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error("Either packageId or plan is required"));
            }
            return ok("Order created", result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/payment/verify
    // Verify Razorpay payment and activate subscription
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/payment/verify")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyPayment(@RequestBody Map<String, String> body) {
        try {
            String orderId = body.get("razorpay_order_id");
            String paymentId = body.get("razorpay_payment_id");
            String signature = body.get("razorpay_signature");

            if (orderId == null || paymentId == null || signature == null) {
                return ResponseEntity.badRequest().body(
                        ApiResponse.error("razorpay_order_id, razorpay_payment_id and razorpay_signature are required"));
            }
            Map<String, Object> result = paymentService.verifyAndActivate(orderId, paymentId, signature);
            return ok("Payment verified and subscription activated", result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/payment/history
    // Contractor's own payment history
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/payment/history")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPaymentHistory() {
        Long contractorId = getContractorId();
        return ok(paymentService.getHistory(contractorId));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/contractor/leads/{assignmentId}/mark-interested
    // Toggle interested status of a lead
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/leads/{assignmentId}/mark-interested")
    public ResponseEntity<ApiResponse<AssignmentResponse>> markLeadAsInterested(
            @PathVariable Long assignmentId) {
        Contractor c = requirePaidSubscription(getContractor());
        return ok("Interested status updated", assignmentService.markLeadAsInterested(assignmentId, c.getId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/contractor/leads/interested
    // Get leads marked as interested by this contractor
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/leads/interested")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getInterestedLeads() {
        Contractor c = requirePaidSubscription(getContractor());
        return ok(assignmentService.getInterestedLeads(c.getId()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Legacy aliases: /assignments/{id}/... — kept for backward compatibility
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/assignments/{assignmentId}/accept")
    public ResponseEntity<ApiResponse<AssignmentResponse>> acceptLeadLegacy(@PathVariable Long assignmentId) {
        return acceptLead(assignmentId);
    }

    @PostMapping("/assignments/{assignmentId}/action")
    public ResponseEntity<ApiResponse<AssignmentResponse>> contractorActionLegacy(
            @PathVariable Long assignmentId,
            @RequestBody ContractorActionRequest req) {
        return contractorAction(assignmentId, req);
    }

    @PostMapping("/assignments/{assignmentId}/reject")
    public ResponseEntity<ApiResponse<AssignmentResponse>> rejectLeadLegacy(
            @PathVariable Long assignmentId,
            @RequestBody(required = false) Map<String, String> body) {
        return rejectLead(assignmentId, body);
    }
}
