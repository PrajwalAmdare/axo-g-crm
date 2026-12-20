package com.axog.crm.service;

import com.axog.crm.dto.request.AssignLeadRequest;
import com.axog.crm.dto.request.ContractorActionRequest;
import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.entity.*;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LeadAssignmentService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LeadAssignmentService.class);

    private static final int EXPIRY_HOURS = 48;

    private static final Set<ContractorAction> ALLOWED_ACTIONS = Collections
            .unmodifiableSet(new HashSet<>(Arrays.asList(
                    ContractorAction.CALLED,
                    ContractorAction.MEETING_FIXED,
                    ContractorAction.VISIT_FIXED,
                    ContractorAction.SITE_FINAL,
                    ContractorAction.NOT_INTERESTED,
                    ContractorAction.TOO_FAR,
                    ContractorAction.CUSTOMER_NOT_AVAILABLE,
                    ContractorAction.BLANK)));

    private final LeadAssignmentRepository assignRepo;
    private final LeadRepository leadRepo;
    private final ContractorRepository contractorRepo;
    private final LeadStatusHistoryRepository historyRepo;
    private final AuditLogService audit;
    private final PushNotificationService pushService;
    private final WhatsAppService whatsAppService;
    private final AdminNotificationService adminNotifService;

    @Autowired(required = false)
    private EmployeeRepository employeeRepo;

    @Autowired
    public LeadAssignmentService(LeadAssignmentRepository assignRepo,
                                 LeadRepository leadRepo,
                                 ContractorRepository contractorRepo,
                                 LeadStatusHistoryRepository historyRepo,
                                 AuditLogService audit,
            PushNotificationService pushService,
            WhatsAppService whatsAppService,
            AdminNotificationService adminNotifService) {
        this.assignRepo = assignRepo;
        this.leadRepo = leadRepo;
        this.contractorRepo = contractorRepo;
        this.historyRepo = historyRepo;
        this.audit = audit;
        this.pushService = pushService;
        this.whatsAppService = whatsAppService;
        this.adminNotifService = adminNotifService;
    }

    private String currentUser() {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymousUser";
    }

    // ───────────────── ASSIGN LEAD ─────────────────
    @Transactional
    public List<AssignmentResponse> assignLead(Long leadId, AssignLeadRequest req) {

        Lead lead = leadRepo.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", leadId));

       if (req.getContractorIds().size() > 10) {
           throw new BadRequestException("Max 10 contractors allowed");
       }

    List<AssignmentResponse> result = new ArrayList<>();
    String assignedBy = currentUser();

    for (Long contractorId : req.getContractorIds()) {

        Optional<LeadAssignment> existingOpt = assignRepo.findByLeadIdAndContractorId(leadId, contractorId);
        if (existingOpt.isPresent()) {
            LeadAssignment existing = existingOpt.get();

            Contractor contractor = contractorRepo.findById(contractorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", contractorId));

            if (!contractor.isAvailable()) {
                throw new BadRequestException(contractor.getContractorName() + " not available");
            }

            // Reactivate/resend the lead to this contractor
            existing.setStatus(AssignmentStatus.SEND);
            existing.setPhoneRevealed(false);
            existing.setExpiresAt(LocalDateTime.now().plusHours(EXPIRY_HOURS));
            existing.setAssignedBy(assignedBy);
            existing.setContractorNote(req.getNote());
            existing.setContractorAction(null); // Reset previous actions
            existing.setSeenAt(null); // Reset seen timestamp
            existing.setAcceptedAt(null); // Reset accepted timestamp
            existing.setCreatedAt(LocalDateTime.now()); // ✅ Update creation timestamp so it shows at the top of the
                                                        // contractor's app!

            // Save the reactivated assignment
            LeadAssignment saved = assignRepo.save(existing);

            // Push notification to contractor
            try {
                pushService.notifyNewLead(saved);
            } catch (Exception ex) {
                log.warn("[FCM] Push failed for assignment {}: {}",
                        saved.getId(), ex.getMessage());
            }



            // WhatsApp notification to Customer
            try {
                whatsAppService.sendLeadAssignedNotification(lead, contractor.getContractorName(),
                        contractor.getMobile());
            } catch (Exception e) {
                log.warn("[WhatsApp] Failed to send assignment message: {}", e.getMessage());
            }

            // WhatsApp notification to Contractor
            try {
                whatsAppService.sendLeadAssignedToContractorNotification(contractor.getMobile(),
                        contractor.getContractorName(), lead);
            } catch (Exception e) {
                log.warn("[WhatsApp] Failed to send contractor assignment message: {}", e.getMessage());
            }

            result.add(AssignmentResponse.from(saved, true));
            continue;
        }

        Contractor contractor = contractorRepo.findById(contractorId)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", contractorId));

        if (!contractor.isAvailable()) {
            throw new BadRequestException(contractor.getContractorName() + " not available");
        }

        LeadAssignment assignment = new LeadAssignment();
        assignment.setLead(lead);
        assignment.setContractor(contractor);
        assignment.setStatus(AssignmentStatus.SEND);
        assignment.setPhoneRevealed(false);
        assignment.setExpiresAt(LocalDateTime.now().plusHours(EXPIRY_HOURS));
        assignment.setAssignedBy(assignedBy);
        assignment.setContractorNote(req.getNote());

        // ✅ SAVE FIRST
        LeadAssignment saved = assignRepo.save(assignment);

        // ✅ PUSH NOTIFICATION (SAFE)
        try {
            pushService.notifyNewLead(saved);
        } catch (Exception ex) {
            log.warn("[FCM] Push failed for assignment {}: {}",
                    saved.getId(), ex.getMessage());
        }



        // WhatsApp notification to Customer
        try {
            whatsAppService.sendLeadAssignedNotification(lead, contractor.getContractorName(), contractor.getMobile());
        } catch (Exception e) {
            log.warn("[WhatsApp] Failed to send assignment message: {}", e.getMessage());
        }

        // WhatsApp notification to Contractor
        try {
            whatsAppService.sendLeadAssignedToContractorNotification(contractor.getMobile(),
                    contractor.getContractorName(), lead);
        } catch (Exception e) {
            log.warn("[WhatsApp] Failed to send contractor assignment message: {}", e.getMessage());
        }

        result.add(AssignmentResponse.from(saved, true));
    }

    if (!result.isEmpty()) {
        lead.setAssignmentStatus(AssignmentStatus.SEND);
        leadRepo.save(lead);

        // No need to change LeadStatus to ASSIGNED anymore as per new logic
    }

    return result;
}

    @Transactional
    public AssignmentResponse acceptLead(Long assignmentId, Long contractorId) {

        LeadAssignment a = findAndValidate(assignmentId, contractorId);

        if (a.getStatus() == AssignmentStatus.EXPIRED)
            throw new BadRequestException("Lead expired");

        a.setStatus(AssignmentStatus.ACCEPTED);
        a.setPhoneRevealed(true);
        a.setAcceptedAt(LocalDateTime.now());

        Contractor contractor = a.getContractor();


        Lead lead = a.getLead();
        lead.setAssignmentStatus(AssignmentStatus.ACCEPTED);
        leadRepo.save(lead);

        return AssignmentResponse.from(assignRepo.save(a), false);
    }

    @Transactional
    public AssignmentResponse rejectLead(Long assignmentId, Long contractorId, String reason) {
        LeadAssignment a = findAndValidate(assignmentId, contractorId);

        // Update Assignment status
        a.setStatus(AssignmentStatus.RECALLED);
        a.setContractorAction(ContractorAction.UNASSIGNED);
        a.setContractorNote(reason);
        assignRepo.save(a);

        // Preserve existing lead status when contractor rejects (do not auto-convert to HOT)
        Lead lead = a.getLead();
        LeadStatus existingStatus = lead.getStatus();
        lead.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        leadRepo.save(lead);

        recordHistory(lead, existingStatus, existingStatus, "Lead rejected by contractor. Reason: " + reason,
                "CONTRACTOR");

        return AssignmentResponse.from(a, false);
    }

    // ───────────────── CONTRACTOR ACTION ─────────────────
    @Transactional
    public AssignmentResponse contractorAction(Long assignmentId,
            Long contractorId,
            ContractorActionRequest req) {

        LeadAssignment a = findAndValidate(assignmentId, contractorId);

        ContractorAction action = req.getAction();

        // Validate allowed actions
        if (!ALLOWED_ACTIONS.contains(action)) {
            throw new BadRequestException("Invalid contractor action: " + action);
        }

        // Prevent invalid flow
        if (a.getStatus() == AssignmentStatus.SEND &&
                action == ContractorAction.SITE_FINAL) {
            throw new BadRequestException("Accept lead before finalizing");
        }

        // Save contractor action
        a.setContractorAction(action);
        a.setContractorNote(req.getNote());

        // 🔥 SYSTEM STATUS LOGIC (IMPORTANT)
        switch (action) {

            case CALLED:
            case MEETING_FIXED:
            case VISIT_FIXED:
            case SITE_FINAL:
            case CUSTOMER_NOT_AVAILABLE:
            case BLANK:
                a.setStatus(AssignmentStatus.ACCEPTED);
                break;

            case NOT_INTERESTED:
            case TOO_FAR:
                a.setStatus(AssignmentStatus.RECALLED);
                break;
        }

        // Reveal phone if needed
        if (!Boolean.TRUE.equals(a.getPhoneRevealed())
                && action != ContractorAction.NOT_INTERESTED
                && action != ContractorAction.TOO_FAR) {
            a.setPhoneRevealed(true);
            a.setAcceptedAt(LocalDateTime.now());
        }

        LeadAssignment saved = assignRepo.save(a);

        // Sync with Lead
        Lead lead = saved.getLead();
        LeadStatus oldStatus = lead.getStatus();
        lead.setAssignmentStatus(saved.getStatus());
        lead.setLastContractorAction(action);
        lead.setLastContractorNote(req.getNote());

        // 🔥 Specific actions that update LeadStatus too
        if (action == ContractorAction.NOT_INTERESTED) {
            lead.setStatus(LeadStatus.NOT_INTERESTED);
        } else if (action == ContractorAction.SITE_FINAL) {
            lead.setStatus(LeadStatus.SITE_FINAL);
        }

        leadRepo.save(lead);

        if (lead.getStatus() != oldStatus) {
            recordHistory(lead, oldStatus, lead.getStatus(), "Status updated via contractor action: " + action,
                    "CONTRACTOR");
        }

        // 🎯 SITE_FINAL logic
        if (action == ContractorAction.SITE_FINAL) {
            Contractor contractor = saved.getContractor();


            audit.log("SITE_FINAL",
                    "LEAD",
                    saved.getLead().getId(),
                    null,
                    contractor.getContractorName(),
                    req.getNote());
        }

    return AssignmentResponse.from(saved, false);
}

// ───────────────── GET CONTRACTOR LEADS ─────────────────
    public List<AssignmentResponse> getContractorLeads(Long contractorId,
            int page,
            int size) {

        List<LeadAssignment> assignments = assignRepo.findActiveForContractor(contractorId,
                PageRequest.of(page, size)).getContent();

        LocalDateTime now = LocalDateTime.now();
        for (LeadAssignment a : assignments) {
            if (a.getSeenAt() == null) {
                a.setSeenAt(now);
                assignRepo.save(a);
            }
        }

        return assignments.stream()
                .map(a -> AssignmentResponse.from(a, true))
                .collect(Collectors.toList());
    }

    // ───────────────── GET CONTRACTOR LEAD DETAIL ─────────────────
    public AssignmentResponse getContractorLeadDetail(Long assignmentId, Long contractorId) {
        LeadAssignment a = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("LeadAssignment", "id", assignmentId));
        if (a.getContractor() == null || !a.getContractor().getId().equals(contractorId)) {
            throw new BadRequestException("Access denied to this assignment");
        }
        if (a.getSeenAt() == null) {
            a.setSeenAt(LocalDateTime.now());
            assignRepo.save(a);
        }
        return AssignmentResponse.from(a, !Boolean.TRUE.equals(a.getPhoneRevealed()));
    }

    // ───────────────── RECALL ASSIGNMENT ─────────────────
    @Transactional
    public void recallAssignment(Long assignmentId) {

        LeadAssignment a = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", assignmentId));

        if (a.getStatus() != AssignmentStatus.SEND)
            throw new BadRequestException("Only SEND assignments can be recalled");

        a.setStatus(AssignmentStatus.RECALLED);
        assignRepo.save(a);

        long active = assignRepo.countByLeadIdAndStatusIn(
                a.getLead().getId(),
                Arrays.asList(AssignmentStatus.SEND, AssignmentStatus.ACCEPTED));

        if (active == 0) {
            Lead lead = a.getLead();
            LeadStatus existingStatus = lead.getStatus();
            lead.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
            leadRepo.save(lead);

            recordHistory(lead,
                    existingStatus,
                    existingStatus,
                    "Assignment recalled",
                    currentUser());
        } else {
            // Even if not back to UNASSIGNED, update the current assignment status field on
            // lead
            Lead lead = a.getLead();
            lead.setAssignmentStatus(AssignmentStatus.RECALLED);
            leadRepo.save(lead);
        }
    }

    // ───────────────── AUTO EXPIRY ─────────────────
    @Transactional
    public int expireOldAssignments() {

        List<LeadAssignment> expired =
                assignRepo.findExpiredAssignments(LocalDateTime.now());

        int count = 0;

        for (LeadAssignment a : expired) {

            a.setStatus(AssignmentStatus.EXPIRED);
            assignRepo.save(a);

            Lead lead = a.getLead();
            long active = assignRepo.countByLeadIdAndStatusIn(
                    lead.getId(),
                    Arrays.asList(AssignmentStatus.SEND, AssignmentStatus.ACCEPTED));

            if (active == 0) {
                LeadStatus existingStatus = lead.getStatus();
                lead.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
                leadRepo.save(lead);

                recordHistory(lead,
                        existingStatus,
                        existingStatus,
                        "Auto expired",
                        "SYSTEM");
            } else {
                lead.setAssignmentStatus(AssignmentStatus.EXPIRED);
                leadRepo.save(lead);
            }

            count++;
        }

        return count;
    }

    // ───────────────── HELPERS ─────────────────
    private LeadAssignment findAndValidate(Long assignmentId, Long contractorId) {

        LeadAssignment a = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", assignmentId));

        if (!a.getContractor().getId().equals(contractorId)) {
            throw new BadRequestException("Invalid contractor");
        }

        return a;
    }

    private void recordHistory(Lead lead,
            LeadStatus from,
            LeadStatus to,
            String note,
            String by) {

        LeadStatusHistory h = new LeadStatusHistory();
        h.setLead(lead);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setNote(note);
        h.setChangedBy(by);

        historyRepo.save(h);
    }

    public List<AssignmentResponse> getAssignmentsForLead(Long leadId) {

        List<LeadAssignment> assignments = assignRepo.findByLeadIdOrderByCreatedAtDesc(leadId);

        return assignments.stream()
                .map(a -> AssignmentResponse.from(a, false)) // admin view → full phone
                .sorted(java.util.Comparator.comparing(a -> Boolean.TRUE.equals(a.getOtherDistrict())))
                .collect(Collectors.toList());
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignmentsForContractor(Long contractorId) {
        Contractor c = contractorRepo.findById(contractorId)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", contractorId));

        String username = currentUser();
        Employee emp = (!"anonymousUser".equals(username) && employeeRepo != null)
                ? employeeRepo.findByUsername(username).orElse(null)
                : null;

        List<LeadAssignment> assignments;
        if (emp != null && emp.getRole() != com.axog.crm.enums.Role.SUPER_ADMIN
                && !"ALL".equalsIgnoreCase(emp.getAssignedDistricts())) {
            List<String> empDistricts = emp.getDistrictList();
            if (!com.axog.crm.util.AddressSanitizer.contractorServesAnyDistrict(
                    c.getDistrict(), c.getServiceDistricts(), empDistricts)) {
                throw new BadRequestException("You can only view contractors serving your assigned districts.");
            }
            List<String> districtTokens = com.axog.crm.util.AddressSanitizer.expandLowerDistrictTokens(empDistricts);
            if (districtTokens.isEmpty()) {
                return Collections.emptyList();
            }
            assignments = assignRepo.findByContractorIdAndLeadDistricts(contractorId, districtTokens);
        } else {
            assignments = assignRepo.findByContractorIdOrderByPriorityDescCreatedAtDesc(contractorId);
        }

        return assignments.stream()
                .map(a -> AssignmentResponse.from(a, false))
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateAssignmentPriority(Long assignmentId, Integer priority) {
        LeadAssignment a = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", assignmentId));
        a.setPriority(priority);
        assignRepo.save(a);
    }

    public List<AssignmentResponse> getStarredLeads(Long contractorId) {
        return assignRepo.findStarredForContractor(contractorId)
                .stream()
                .map(a -> AssignmentResponse.from(a, true))
                .collect(Collectors.toList());
    }

    // ───────────────── INTERESTED LEADS ─────────────────
    @Transactional
    public AssignmentResponse markLeadAsInterested(Long assignmentId, Long contractorId) {
        LeadAssignment a = findAndValidate(assignmentId, contractorId);
        Lead lead = a.getLead();
        Contractor contractor = a.getContractor();

        boolean currentlyInterested = Boolean.TRUE.equals(a.getIsInterested());

        if (a.getStatus() != AssignmentStatus.ACCEPTED) {
            throw new BadRequestException("You must accept the lead before marking it as interested.");
        }

        if (currentlyInterested) {
            throw new BadRequestException("Lead is already marked as interested and cannot be changed.");
        }

        // Mark on the assignment
        a.setIsInterested(true);
        a.setInterestedMarkedByAdmin(null);
        
        // Increment total interested leads on contractor
        contractor.setTotalInterestedLeads(contractor.getTotalInterestedLeads() + 1);
        
        audit.log("MARKED_INTERESTED", "LEAD", lead.getId(), null, contractor.getContractorName(), "Contractor marked lead as interested");
        
        // Notify admin
        String title = "Interested Customer!";
        String message = contractor.getContractorName() + " has marked " + (lead.getCustomerName() != null ? lead.getCustomerName() : "a lead") + " as interested.";
        String linkUrl = "/admin/leads/matching?contractorId=" + contractor.getId();
        adminNotifService.createNotification(title, message, linkUrl);

        leadRepo.save(lead);
        contractorRepo.save(contractor);

        return AssignmentResponse.from(a, false);
    }

    public List<AssignmentResponse> getInterestedLeads(Long contractorId) {
        return assignRepo.findInterestedForContractor(contractorId)
                .stream()
                .map(a -> AssignmentResponse.from(a, true))
                .collect(Collectors.toList());
    }
}
