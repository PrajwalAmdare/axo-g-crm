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

    // All active assignments for a contractor
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status IN ('SEND','SENT','ACCEPTED') " +
            "ORDER BY a.priority DESC, a.createdAt DESC")
    Page<LeadAssignment> findActiveForContractor(
            @Param("contractorId") Long contractorId,
            Pageable pageable);

    // All non-recalled assignments for contractor app (includes active + EXPIRED/NOT_ACCEPTED)
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status IN ('SEND','SENT','ACCEPTED','EXPIRED') " +
            "ORDER BY CASE WHEN a.status = com.axog.crm.enums.AssignmentStatus.EXPIRED THEN 1 ELSE 0 END ASC, " +
            "a.priority DESC, a.createdAt DESC")
    Page<LeadAssignment> findForContractorApp(
            @Param("contractorId") Long contractorId,
            Pageable pageable);

    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status IN :statuses " +
            "ORDER BY a.priority DESC, a.createdAt DESC")
    Page<LeadAssignment> findForContractorByStatuses(
            @Param("contractorId") Long contractorId,
            @Param("statuses") List<AssignmentStatus> statuses,
            Pageable pageable);

    @Query("SELECT " +
            "COUNT(a), " +
            "SUM(CASE WHEN a.status IN ('SEND','SENT') THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status IN ('SEND','SENT') AND (a.isViewed = false OR a.isViewed IS NULL) THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status = com.axog.crm.enums.AssignmentStatus.EXPIRED THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status = com.axog.crm.enums.AssignmentStatus.RECALLED THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status IN ('SEND','SENT','ACCEPTED') AND l.status = com.axog.crm.enums.LeadStatus.HOT THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status IN ('SEND','SENT','ACCEPTED') AND l.status = com.axog.crm.enums.LeadStatus.WARM THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status IN ('SEND','SENT','ACCEPTED') AND l.status = com.axog.crm.enums.LeadStatus.COLD THEN 1L ELSE 0L END), " +
            "SUM(CASE WHEN a.status IN ('SEND','SENT','ACCEPTED') AND (a.isInterested = true OR l.status = com.axog.crm.enums.LeadStatus.INTERESTED) THEN 1L ELSE 0L END) " +
            "FROM LeadAssignment a JOIN a.lead l " +
            "WHERE a.contractor.id = :contractorId")
    List<Object[]> summarizeForContractorApp(@Param("contractorId") Long contractorId);

    List<LeadAssignment> findByContractorIdOrderByPriorityDescCreatedAtDesc(Long contractorId);
    List<LeadAssignment> findByContractorIdOrderByCreatedAtDesc(Long contractorId);

    // Check if contractor already has this lead
    Optional<LeadAssignment> findByLeadIdAndContractorId(
            Long leadId, Long contractorId);

    // Count active (non-expired) assignments per lead
    long countByLeadIdAndStatusIn(Long leadId, List<AssignmentStatus> statuses);

    // For auto-expiry scheduler (both SEND and SENT pending assignments past 48h)
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.status IN ('SEND', 'SENT') " +
            "AND a.expiresAt <= :now")
    List<LeadAssignment> findExpiredAssignments(
            @Param("now") LocalDateTime now);

    // Contractor's starred/pinned leads (active assignments only)
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status IN ('SEND','SENT','ACCEPTED') " +
            "AND a.contractorAction IN ('CALLED','MEETING_FIXED','VISIT_FIXED') " +
            "ORDER BY a.createdAt DESC")
    List<LeadAssignment> findStarredForContractor(
            @Param("contractorId") Long contractorId);

    // Contractor's interested leads (active assignments only)
    @Query("SELECT a FROM LeadAssignment a " +
            "WHERE a.contractor.id = :contractorId " +
            "AND a.status IN ('SEND','SENT','ACCEPTED') " +
            "AND a.isInterested = true " +
            "ORDER BY a.createdAt DESC")
    List<LeadAssignment> findInterestedForContractor(
            @Param("contractorId") Long contractorId);

    // Performance metrics
    long countByContractorId(Long contractorId);
    long countByContractorIdAndStatus(Long contractorId, AssignmentStatus status);
    long countByContractorIdAndIsInterestedTrue(Long contractorId);
    long countByLeadId(Long leadId);

    @Query("SELECT COUNT(a) FROM LeadAssignment a " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status IN ('SEND','SENT','ACCEPTED')")
    long countActiveByContractorId(@Param("contractorId") Long contractorId);

    @Query("SELECT COUNT(a) FROM LeadAssignment a " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "AND a.isInterested = true")
    long countActiveInterestedByContractorId(@Param("contractorId") Long contractorId);

    @Query("SELECT COUNT(a) FROM LeadAssignment a " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "AND a.contractorAction = com.axog.crm.enums.ContractorAction.SITE_FINAL")
    long countActiveFinalsByContractorId(@Param("contractorId") Long contractorId);

    @Query("SELECT l.status, COUNT(a) FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "GROUP BY l.status")
    List<Object[]> countActiveByContractorIdGroupedByLeadStatus(@Param("contractorId") Long contractorId);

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

    // District-scoped queries for multi-district contractor visibility
    @Query("SELECT a FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id = :contractorId " +
           "AND LOWER(TRIM(l.district)) IN :districts " +
           "ORDER BY a.priority DESC, a.createdAt DESC")
    List<LeadAssignment> findByContractorIdAndLeadDistricts(
            @Param("contractorId") Long contractorId,
            @Param("districts") List<String> districts);

    @Query("SELECT COUNT(a) FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "AND LOWER(TRIM(l.district)) IN :districts")
    long countByContractorIdAndLeadDistricts(
            @Param("contractorId") Long contractorId,
            @Param("districts") List<String> districts);

    @Query("SELECT COUNT(a) FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status = :status " +
           "AND LOWER(TRIM(l.district)) IN :districts")
    long countByContractorIdAndStatusAndLeadDistricts(
            @Param("contractorId") Long contractorId,
            @Param("status") AssignmentStatus status,
            @Param("districts") List<String> districts);

    @Query("SELECT COUNT(a) FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "AND a.isInterested = true " +
           "AND LOWER(TRIM(l.district)) IN :districts")
    long countByContractorIdAndInterestedTrueAndLeadDistricts(
            @Param("contractorId") Long contractorId,
            @Param("districts") List<String> districts);

    @Query("SELECT l.status, COUNT(a) FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id = :contractorId " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "AND LOWER(TRIM(l.district)) IN :districts " +
           "GROUP BY l.status")
    List<Object[]> countByContractorIdGroupedByLeadStatusAndLeadDistricts(
            @Param("contractorId") Long contractorId,
            @Param("districts") List<String> districts);

    @Query("SELECT a.contractor.id, " +
           "COUNT(a), " +
           "SUM(CASE WHEN a.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN a.isInterested = true THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN a.contractorAction = com.axog.crm.enums.ContractorAction.SITE_FINAL THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.HOT THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.WARM THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.COLD THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.INTERESTED THEN 1L ELSE 0L END) " +
           "FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id IN :contractorIds " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "GROUP BY a.contractor.id")
    List<Object[]> summarizeActiveMetricsByContractor(
            @Param("contractorIds") List<Long> contractorIds);

    @Query("SELECT a.contractor.id, " +
           "COUNT(a), " +
           "SUM(CASE WHEN a.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN a.isInterested = true THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN a.contractorAction = com.axog.crm.enums.ContractorAction.SITE_FINAL THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.HOT THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.WARM THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.COLD THEN 1L ELSE 0L END), " +
           "SUM(CASE WHEN l.status = com.axog.crm.enums.LeadStatus.INTERESTED THEN 1L ELSE 0L END) " +
           "FROM LeadAssignment a JOIN a.lead l " +
           "WHERE a.contractor.id IN :contractorIds " +
           "AND a.status IN ('SEND','SENT','ACCEPTED') " +
           "AND LOWER(TRIM(l.district)) IN :districts " +
           "GROUP BY a.contractor.id")
    List<Object[]> summarizeActiveMetricsByContractorAndDistricts(
            @Param("contractorIds") List<Long> contractorIds,
            @Param("districts") List<String> districts);
}
