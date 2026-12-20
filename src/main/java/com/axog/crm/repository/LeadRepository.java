package com.axog.crm.repository;

import com.axog.crm.entity.Lead;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {

        // ── Main filtered query ──────────────────────────────────────────────
        // allDistricts = true → SUPER_ADMIN (skip district filter)
        // allDistricts = false → Employee (filter by their district list)
        // allAdminAreas = true → no admin selected, no geographic restriction
        // allAdminAreas = false → filter by the selected admin's assigned states & districts
        @Query("SELECT l FROM Lead l WHERE " +
                        "(:hasStatus = false OR l.status IN :statusList) AND " +
                        "(:hasAssignStatus = false OR " +
                        "(:includeUnassigned = false AND l.status NOT IN (com.axog.crm.enums.LeadStatus.NOT_INTERESTED, com.axog.crm.enums.LeadStatus.WORK_STARTED, com.axog.crm.enums.LeadStatus.CANCELLED, com.axog.crm.enums.LeadStatus.SITE_FINAL) AND EXISTS (SELECT 1 FROM LeadAssignment la WHERE la.lead = l AND la.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED)) OR " +
                        "(:includeUnassigned = true AND l.status IN (com.axog.crm.enums.LeadStatus.HOT, com.axog.crm.enums.LeadStatus.WARM, com.axog.crm.enums.LeadStatus.INTERESTED) AND NOT EXISTS (SELECT 1 FROM LeadAssignment la WHERE la.lead = l AND la.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED))) AND " +
                        "(:district IS NULL OR LOWER(l.district) LIKE LOWER(CONCAT('%',:district,'%'))) AND " +
                        "(:stateName IS NULL OR LOWER(l.state) LIKE LOWER(CONCAT('%',:stateName,'%'))) AND " +
                        "(:work IS NULL OR LOWER(l.constructionWork) LIKE LOWER(CONCAT('%',:work,'%'))) AND " +
                        "(:allAdminAreas = true OR l.state IN :adminStates) AND " +
                        "(:allAdminDistricts = true OR l.district IN :adminDistricts) AND " +
                        "(:fromDate IS NULL OR l.createdAt >= :fromDate) AND " +
                        "(:toDate IS NULL OR l.createdAt <= :toDate) AND " +
                        "(:search IS NULL OR (" +
                        "    LOWER(l.customerName) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
                        "    l.mobile LIKE CONCAT('%',:search,'%') OR " +
                        "    LOWER(l.address) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
                        "    LOWER(l.district) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
                        "    LOWER(l.workArea) LIKE LOWER(CONCAT('%',:search,'%'))" +
                        ")) AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        Page<Lead> findWithFilters(
                        @Param("hasStatus") boolean hasStatus,
                        @Param("statusList") List<LeadStatus> statusList,
                        @Param("hasAssignStatus") boolean hasAssignStatus,
                        @Param("includeUnassigned") boolean includeUnassigned,
                        @Param("district") String district,
                        @Param("stateName") String stateName,
                        @Param("work") String work,
                        @Param("allAdminAreas") boolean allAdminAreas,
                        @Param("adminStates") List<String> adminStates,
                        @Param("allAdminDistricts") boolean allAdminDistricts,
                        @Param("adminDistricts") List<String> adminDistricts,
                        @Param("fromDate") java.time.LocalDateTime fromDate,
                        @Param("toDate") java.time.LocalDateTime toDate,
                        @Param("search") String search,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts,
                        Pageable pageable);
 
        // ── Count per status (respects district binding) ─────────────────────
        @Query("SELECT l.status, COUNT(l) FROM Lead l WHERE " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "GROUP BY l.status")
        List<Object[]> countGroupedByStatus(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);
 
        @Query("SELECT l.assignmentStatus, COUNT(l) FROM Lead l WHERE " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "GROUP BY l.assignmentStatus")
        List<Object[]> countGroupedByAssignmentStatus(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);
 
        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "(:allDistricts = true OR l.district IN :districts) AND " +
                        "l.status NOT IN (com.axog.crm.enums.LeadStatus.NOT_INTERESTED, com.axog.crm.enums.LeadStatus.WORK_STARTED, com.axog.crm.enums.LeadStatus.CANCELLED, com.axog.crm.enums.LeadStatus.SITE_FINAL) AND " +
                        "EXISTS (SELECT 1 FROM LeadAssignment la WHERE la.lead = l AND la.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED)")
        long countAssignedLeads(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "(:allDistricts = true OR l.district IN :districts) AND " +
                        "NOT EXISTS (SELECT 1 FROM LeadAssignment la WHERE la.lead = l AND la.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED) AND " +
                        "l.status IN (com.axog.crm.enums.LeadStatus.HOT, com.axog.crm.enums.LeadStatus.WARM, com.axog.crm.enums.LeadStatus.INTERESTED)")
        long countUnassignedFilteredLeads(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        // ── Count per status with optional Admin territory filter ───────────
        @Query("SELECT l.status, COUNT(l) FROM Lead l WHERE " +
                        "(:allAdminAreas = true OR l.state IN :adminStates) AND " +
                        "(:allAdminDistricts = true OR l.district IN :adminDistricts) AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "GROUP BY l.status")
        List<Object[]> countGroupedByStatusWithAdminFilter(
                        @Param("allAdminAreas") boolean allAdminAreas,
                        @Param("adminStates") List<String> adminStates,
                        @Param("allAdminDistricts") boolean allAdminDistricts,
                        @Param("adminDistricts") List<String> adminDistricts,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "(:allAdminAreas = true OR l.state IN :adminStates) AND " +
                        "(:allAdminDistricts = true OR l.district IN :adminDistricts) AND " +
                        "(:allDistricts = true OR l.district IN :districts) AND " +
                        "l.status NOT IN (com.axog.crm.enums.LeadStatus.NOT_INTERESTED, com.axog.crm.enums.LeadStatus.WORK_STARTED, com.axog.crm.enums.LeadStatus.CANCELLED, com.axog.crm.enums.LeadStatus.SITE_FINAL) AND " +
                        "EXISTS (SELECT 1 FROM LeadAssignment la WHERE la.lead = l AND la.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED)")
        long countAssignedLeadsWithAdminFilter(
                        @Param("allAdminAreas") boolean allAdminAreas,
                        @Param("adminStates") List<String> adminStates,
                        @Param("allAdminDistricts") boolean allAdminDistricts,
                        @Param("adminDistricts") List<String> adminDistricts,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "(:allAdminAreas = true OR l.state IN :adminStates) AND " +
                        "(:allAdminDistricts = true OR l.district IN :adminDistricts) AND " +
                        "(:allDistricts = true OR l.district IN :districts) AND " +
                        "NOT EXISTS (SELECT 1 FROM LeadAssignment la WHERE la.lead = l AND la.status = com.axog.crm.enums.AssignmentStatus.ACCEPTED) AND " +
                        "l.status IN (com.axog.crm.enums.LeadStatus.HOT, com.axog.crm.enums.LeadStatus.WARM, com.axog.crm.enums.LeadStatus.INTERESTED)")
        long countUnassignedFilteredLeadsWithAdminFilter(
                        @Param("allAdminAreas") boolean allAdminAreas,
                        @Param("adminStates") List<String> adminStates,
                        @Param("allAdminDistricts") boolean allAdminDistricts,
                        @Param("adminDistricts") List<String> adminDistricts,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        // ── Distinct districts (for filter dropdown) ─────────────────────────
        @Query("SELECT DISTINCT l.district FROM Lead l " +
                        "WHERE l.district IS NOT NULL ORDER BY l.district")
        List<String> findDistinctDistricts();

        // ── Simple count by status ────────────────────────────────────────────
        long countByStatus(LeadStatus status);

        // ── Today's leads ─────────────────────────────────────────────────────
        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "FUNCTION('DATE', l.createdAt) = CURRENT_DATE AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        long countTodayLeads(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        // ── Follow-up Queries ────────────────────────────────────────────────
        @Query("SELECT l FROM Lead l WHERE " +
                        "l.followUpDate = :date AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY l.id DESC")
        List<Lead> findByFollowUpDate(
                        @Param("date") LocalDate date,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT l FROM Lead l WHERE " +
                        "l.followUpDate IS NOT NULL AND " +
                        "l.followUpDate < :today AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY l.followUpDate ASC, l.id DESC")
        List<Lead> findOverdueFollowUps(
                        @Param("today") LocalDate today,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT l FROM Lead l WHERE " +
                        "l.workDate = :date AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY l.id DESC")
        List<Lead> findByWorkDate(
                        @Param("date") String date,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT l FROM Lead l WHERE " +
                        "l.workDate != '' AND l.workDate IS NOT NULL AND " +
                        "(SUBSTRING(l.workDate, 4, 4) < :year OR (SUBSTRING(l.workDate, 4, 4) = :year AND SUBSTRING(l.workDate, 1, 2) < :month)) AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY SUBSTRING(l.workDate, 4, 4) DESC, SUBSTRING(l.workDate, 1, 2) DESC, l.id DESC")
        List<Lead> findOldWorkTracking(
                        @Param("year") String year,
                        @Param("month") String month,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "l.followUpDate = :month AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        long countTodayFollowUps(
                        @Param("month") LocalDate month,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT new com.axog.crm.dto.response.WorkTrackingLeadDto(" +
                        "l.id, l.customerName, l.mobile, l.alternativeMobile, l.address, l.pincode, " +
                        "l.district, l.state, l.constructionWork, l.budget, l.status, l.assignmentStatus, " +
                        "l.workArea, l.workDate, l.followUpDate, l.note, l.createdAt, l.updatedAt) " +
                        "FROM Lead l WHERE " +
                        "l.workDate IN :variants AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY l.id DESC")
        List<com.axog.crm.dto.response.WorkTrackingLeadDto> findWorkTrackingRowsByWorkDateIn(
                        @Param("variants") List<String> variants,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT new com.axog.crm.dto.response.WorkTrackingLeadDto(" +
                        "l.id, l.customerName, l.mobile, l.alternativeMobile, l.address, l.pincode, " +
                        "l.district, l.state, l.constructionWork, l.budget, l.status, l.assignmentStatus, " +
                        "l.workArea, l.workDate, l.followUpDate, l.note, l.createdAt, l.updatedAt) " +
                        "FROM Lead l WHERE " +
                        "l.workDate IS NOT NULL AND l.workDate != '' AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY l.workDate DESC, l.id DESC")
        List<com.axog.crm.dto.response.WorkTrackingLeadDto> findWorkTrackingRowsNotNull(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "l.workDate IN :variants AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        long countByWorkDateIn(
                        @Param("variants") List<String> variants,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT l.workDate FROM Lead l WHERE " +
                        "l.workDate IS NOT NULL AND l.workDate != '' AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        List<String> findScheduledWorkDateStrings(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "l.workDate IS NOT NULL AND l.workDate != '' AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        long countByWorkDateNotNull(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT l FROM Lead l WHERE " +
                        "LOWER(TRIM(l.workDate)) IN :variants AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY l.id DESC")
        List<Lead> findByWorkDateIn(
                        @Param("variants") List<String> variants,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        @Query("SELECT l FROM Lead l WHERE " +
                        "l.workDate IS NOT NULL AND l.workDate != '' AND " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "ORDER BY l.workDate DESC, l.id DESC")
        List<Lead> findByWorkDateNotNull(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        Lead findByMobile(String mobile);

        boolean existsByMobile(String mobile);

        boolean existsByAlternativeMobile(String alternativeMobile);

        boolean existsByMobileAndIdNot(String mobile, Long id);

        boolean existsByAlternativeMobileAndIdNot(String alternativeMobile, Long id);

        List<Lead> findByFollowUpDate(LocalDate today);

        @Query("SELECT l.createdBy, COUNT(l) FROM Lead l WHERE l.createdAt >= :start AND l.createdAt < :end GROUP BY l.createdBy")
        List<Object[]> countCreatedLeadsGroupedByEmployee(
            @Param("start") java.time.LocalDateTime start,
            @Param("end") java.time.LocalDateTime end
        );
}
