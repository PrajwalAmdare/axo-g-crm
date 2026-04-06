package com.axog.crm.service;

import com.axog.crm.dto.request.AssignLeadRequest;
import com.axog.crm.dto.request.ContractorActionRequest;
import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.entity.*;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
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

    private static final int EXPIRY_HOURS = 24;

    @Autowired private LeadAssignmentRepository assignRepo;
    @Autowired private LeadRepository           leadRepo;
    @Autowired private ContractorRepository     contractorRepo;
    @Autowired private LeadStatusHistoryRepository historyRepo;
    @Autowired private AuditLogService          audit;

    private String currentUser() {
        return SecurityContextHolder.getContext()
                .getAuthentication().getName();
    }

    // ── ASSIGN LEAD → 1 or 2 contractors ─────────────────────────────────
    @Transactional
    public List<AssignmentResponse> assignLead(Long leadId,
                                               AssignLeadRequest req) {
        Lead lead = leadRepo.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead not found: " + leadId));

        if (req.getContractorIds().size() > 2)
            throw new RuntimeException("Max 2 contractors per assignment");

        List<AssignmentResponse> results = new ArrayList<>();
        String by = currentUser();

        for (Long cid : req.getContractorIds()) {

            // Skip duplicate assignment
            if (assignRepo.findByLeadIdAndContractorId(leadId, cid).isPresent())
                continue;

            Contractor c = contractorRepo.findById(cid)
                    .orElseThrow(() -> new RuntimeException("Contractor not found: " + cid));

            if (!c.isAvailable())
                throw new RuntimeException(
                        c.getContractorName() + " is not available (blocked or expired)");

            LeadAssignment a = new LeadAssignment();
            a.setLead(lead);
            a.setContractor(c);
            a.setStatus(AssignmentStatus.SENT);
            a.setPhoneRevealed(false);
            a.setExpiresAt(LocalDateTime.now().plusHours(EXPIRY_HOURS));
            a.setAssignedBy(by);
            assignRepo.save(a);

            // Increment contractor's lead count
            c.setTotalLeadsSent(c.getTotalLeadsSent() + 1);
            contractorRepo.save(c);

            results.add(AssignmentResponse.from(a, true));
        }

        // Update lead status to ASSIGNED
        if (!results.isEmpty()) {
            lead.setStatus(LeadStatus.ASSIGNED);
            leadRepo.save(lead);
            recordHistory(lead, LeadStatus.UNASSIGNED,
                    LeadStatus.ASSIGNED, "Lead assigned to contractor(s)", by);
        }

        return results;
    }

    // ── GET ALL ASSIGNMENTS FOR A LEAD (admin view) ───────────────────────
    public List<AssignmentResponse> getAssignmentsForLead(Long leadId) {
        return assignRepo.findByLeadIdOrderByCreatedAtDesc(leadId)
                .stream()
                .map(a -> AssignmentResponse.from(a, false))  // admin sees full phone
                .collect(Collectors.toList());
    }

    // ── CONTRACTOR ACCEPTS LEAD → reveals phone ───────────────────────────
    @Transactional
    public AssignmentResponse acceptLead(Long assignmentId, Long contractorId) {
        LeadAssignment a = findAndValidate(assignmentId, contractorId);

        if (a.getStatus() == AssignmentStatus.EXPIRED)
            throw new RuntimeException("This lead has expired");

        a.setStatus(AssignmentStatus.ACCEPTED);
        a.setPhoneRevealed(true);
        a.setAcceptedAt(LocalDateTime.now());
        return AssignmentResponse.from(assignRepo.save(a), false);
    }

    // ── CONTRACTOR ACTION (called, visit fixed, etc.) ─────────────────────
    @Transactional
    public AssignmentResponse contractorAction(Long assignmentId,
                                               Long contractorId,
                                               ContractorActionRequest req) {
        LeadAssignment a = findAndValidate(assignmentId, contractorId);

        AssignmentStatus newStatus;
        try {
            newStatus = AssignmentStatus.valueOf(req.getAction().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid action: " + req.getAction());
        }

        a.setContractorAction(req.getAction());
        a.setContractorNote(req.getNote());
        a.setStatus(newStatus);

        // If phone not yet revealed but contractor took action → reveal
        if (!Boolean.TRUE.equals(a.getPhoneRevealed())
                && newStatus != AssignmentStatus.NOT_INTERESTED
                && newStatus != AssignmentStatus.TOO_FAR) {
            a.setPhoneRevealed(true);
            a.setAcceptedAt(LocalDateTime.now());
        }

        LeadAssignment saved = assignRepo.save(a);

        // If SITE_FINAL → increment contractor's finals count
        if (newStatus == AssignmentStatus.SITE_FINAL) {
            Contractor c = saved.getContractor();
            c.setTotalFinals(c.getTotalFinals() + 1);
            contractorRepo.save(c);
            audit.log("SITE_FINAL", "LEAD",
                    saved.getLead().getId(),
                    null, c.getContractorName(), req.getNote());
        }

        return AssignmentResponse.from(saved, false);
    }

    // ── GET CONTRACTOR'S ACTIVE LEADS (for Flutter app) ──────────────────
    public List<AssignmentResponse> getContractorLeads(Long contractorId,
                                                       int page, int size) {
        return assignRepo.findActiveForContractor(
                        contractorId,
                        PageRequest.of(page, size))
                .stream()
                .map(a -> AssignmentResponse.from(a, true)) // masked until accepted
                .collect(Collectors.toList());
    }

    // ── RECALL LEAD (admin recalls before contractor acts) ────────────────
    @Transactional
    public void recallAssignment(Long assignmentId) {
        LeadAssignment a = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (a.getStatus() != AssignmentStatus.SENT)
            throw new RuntimeException("Can only recall SENT assignments");

        a.setStatus(AssignmentStatus.RECALLED);
        assignRepo.save(a);

        // If no other active assignments → revert lead to UNASSIGNED
        long active = assignRepo.countByLeadIdAndStatusIn(
                a.getLead().getId(),
                Arrays.asList(AssignmentStatus.SENT, AssignmentStatus.ACCEPTED));

        if (active == 0) {
            Lead lead = a.getLead();
            lead.setStatus(LeadStatus.UNASSIGNED);
            leadRepo.save(lead);
            recordHistory(lead, LeadStatus.ASSIGNED,
                    LeadStatus.UNASSIGNED, "Assignment recalled by admin",
                    currentUser());
        }
    }

    // ── AUTO-EXPIRY (called by scheduler) ────────────────────────────────
    @Transactional
    public int expireOldAssignments() {
        List<LeadAssignment> expired =
                assignRepo.findExpiredAssignments(LocalDateTime.now());

        int count = 0;
        for (LeadAssignment a : expired) {
            a.setStatus(AssignmentStatus.EXPIRED);
            assignRepo.save(a);

            // Check if all assignments for this lead are now expired
            long stillActive = assignRepo.countByLeadIdAndStatusIn(
                    a.getLead().getId(),
                    Arrays.asList(AssignmentStatus.SENT, AssignmentStatus.ACCEPTED));

            if (stillActive == 0) {
                Lead lead = a.getLead();
                lead.setStatus(LeadStatus.UNASSIGNED);
                leadRepo.save(lead);
                recordHistory(lead, LeadStatus.ASSIGNED,
                        LeadStatus.UNASSIGNED,
                        "Auto-expired: no contractor action in 24h", "SYSTEM");
            }
            count++;
        }
        return count;
    }

    // ── helpers ───────────────────────────────────────────────────────────
    private LeadAssignment findAndValidate(Long assignmentId, Long contractorId) {
        LeadAssignment a = assignRepo.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        if (!a.getContractor().getId().equals(contractorId))
            throw new RuntimeException("Assignment does not belong to this contractor");
        return a;
    }

    private void recordHistory(Lead lead, LeadStatus from, LeadStatus to,
                               String note, String by) {
        com.axog.crm.entity.LeadStatusHistory h =
                new com.axog.crm.entity.LeadStatusHistory();
        h.setLead(lead);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setNote(note);
        h.setChangedBy(by);
        historyRepo.save(h);
    }
}