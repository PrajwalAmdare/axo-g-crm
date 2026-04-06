package com.axog.crm.repository;

import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LeadAssignmentRepository
        extends JpaRepository<LeadAssignment, Long> {

    // All assignments for a lead
    List<LeadAssignment> findByLeadIdOrderByCreatedAtDesc(Long leadId);

    // All active assignments for a contractor (for their app)
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status NOT IN ('EXPIRED','RECALLED','NOT_INTERESTED','TOO_FAR') " +
            "ORDER BY a.createdAt DESC")
    Page<LeadAssignment> findActiveForContractor(
            @Param("contractorId") Long contractorId,
            Pageable pageable);

    // Check if contractor already has this lead
    Optional<LeadAssignment> findByLeadIdAndContractorId(
            Long leadId, Long contractorId);

    // Count active (non-expired) assignments per lead
    long countByLeadIdAndStatusIn(Long leadId, List<AssignmentStatus> statuses);

    // For auto-expiry scheduler
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.status = 'SENT' " +
            "AND a.expiresAt <= :now")
    List<LeadAssignment> findExpiredAssignments(
            @Param("now") LocalDateTime now);

    // Contractor's starred/pinned leads
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status IN ('CALLED','MEETING_FIXED','VISIT_FIXED') " +
            "ORDER BY a.createdAt DESC")
    List<LeadAssignment> findStarredForContractor(
            @Param("contractorId") Long contractorId);

    // History for a specific lead + contractor pair
    List<LeadAssignment> findByLeadIdAndContractorIdOrderByCreatedAtDesc(
            Long leadId, Long contractorId);
}