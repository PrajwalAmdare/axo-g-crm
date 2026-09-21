package com.axog.crm.repository;

import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LeadAssignmentRepository
        extends JpaRepository<LeadAssignment, Long> {

    // All assignments for a lead
    List<LeadAssignment> findByLeadIdOrderByCreatedAtDesc(Long leadId);

    @Query("SELECT a FROM LeadAssignment a JOIN FETCH a.contractor WHERE a.lead.id IN :leadIds ORDER BY a.createdAt DESC")
    List<LeadAssignment> findByLeadIdInOrderByCreatedAtDescWithContractor(@Param("leadIds") List<Long> leadIds);

    // All active assignments for a contractor (for their app)
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status IN ('SEND','ACCEPTED') " +
            "ORDER BY a.priority DESC, a.createdAt DESC")
    Page<LeadAssignment> findActiveForContractor(
            @Param("contractorId") Long contractorId,
            Pageable pageable);

    List<LeadAssignment> findByContractorIdOrderByPriorityDescCreatedAtDesc(Long contractorId);
    List<LeadAssignment> findByContractorIdOrderByCreatedAtDesc(Long contractorId);

    // Check if contractor already has this lead
    Optional<LeadAssignment> findByLeadIdAndContractorId(
            Long leadId, Long contractorId);

    // Count active (non-expired) assignments per lead
    long countByLeadIdAndStatusIn(Long leadId, List<AssignmentStatus> statuses);

    // For auto-expiry scheduler
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.status = 'SEND' " +
            "AND a.expiresAt <= :now")
    List<LeadAssignment> findExpiredAssignments(
            @Param("now") LocalDateTime now);

    // Contractor's starred/pinned leads
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.contractorAction IN ('CALLED','MEETING_FIXED','VISIT_FIXED') " +
            "ORDER BY a.createdAt DESC")
    List<LeadAssignment> findStarredForContractor(
            @Param("contractorId") Long contractorId);

    // Contractor's interested leads
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.isInterested = true " +
            "ORDER BY a.createdAt DESC")
    List<LeadAssignment> findInterestedForContractor(
            @Param("contractorId") Long contractorId);

    // Performance metrics
    long countByContractorId(Long contractorId);
    long countByContractorIdAndStatus(Long contractorId, AssignmentStatus status);
    long countByContractorIdAndIsInterestedTrue(Long contractorId);
    long countByLeadId(Long leadId);

    @Query("SELECT l.status, COUNT(a) FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id = :contractorId " +
           "GROUP BY l.status")
    List<Object[]> countByContractorIdGroupedByLeadStatus(@Param("contractorId") Long contractorId);

    // History for a specific lead + contractor pair
    List<LeadAssignment> findByLeadIdAndContractorIdOrderByCreatedAtDesc(
            Long leadId, Long contractorId);

    @Query("SELECT a.assignedBy, COUNT(a) FROM LeadAssignment a WHERE a.createdAt >= :start AND a.createdAt < :end GROUP BY a.assignedBy")
    List<Object[]> countAssignmentsGroupedByEmployee(
        @Param("start") java.time.LocalDateTime start,
        @Param("end") java.time.LocalDateTime end
    );
}
