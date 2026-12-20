package com.axog.crm.repository;

import com.axog.crm.dto.response.LeadStatusHistoryResponse;
import com.axog.crm.entity.LeadStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;

public interface LeadStatusHistoryRepository extends JpaRepository<LeadStatusHistory, Long> {
    List<LeadStatusHistory> findByLeadIdOrderByChangedAtDesc(Long leadId);

    @Query("SELECT new com.axog.crm.dto.response.LeadStatusHistoryResponse(" +
            "h.id, h.lead.id, h.fromStatus, h.toStatus, h.note, h.changedBy, h.changedAt, h.reminderCleared) " +
            "FROM LeadStatusHistory h WHERE h.lead.id = :leadId ORDER BY h.changedAt DESC")
    List<LeadStatusHistoryResponse> findHistoryResponsesByLeadId(@Param("leadId") Long leadId);

    @Query("SELECT COUNT(DISTINCT h.lead.id) FROM LeadStatusHistory h WHERE " +
                    "h.toStatus IN (com.axog.crm.enums.LeadStatus.WORK_STARTED, com.axog.crm.enums.LeadStatus.SITE_FINAL) AND " +
                    "h.changedAt >= :start AND h.changedAt < :end AND " +
                    "(:allDistricts = true OR h.lead.district IN :districts)")
    long countConvertedOnDateRange(
                    @Param("start") java.time.LocalDateTime start,
                    @Param("end") java.time.LocalDateTime end,
                    @Param("allDistricts") boolean allDistricts,
                    @Param("districts") List<String> districts);

    @Query("SELECT h.changedBy, COUNT(h) FROM LeadStatusHistory h WHERE h.changedAt >= :start AND h.changedAt < :end GROUP BY h.changedBy")
    List<Object[]> countStatusUpdatesGroupedByEmployee(
        @Param("start") java.time.LocalDateTime start,
        @Param("end") java.time.LocalDateTime end
    );

    @Query("SELECT h.changedBy, " +
           "COUNT(h), " +
           "SUM(CASE WHEN h.reminderCleared = true THEN 1L ELSE 0L END), " +
           "COUNT(DISTINCT CASE WHEN h.toStatus = com.axog.crm.enums.LeadStatus.NOT_INTERESTED THEN h.lead.id ELSE NULL END), " +
           "COUNT(DISTINCT CASE WHEN h.toStatus = com.axog.crm.enums.LeadStatus.WORK_STARTED THEN h.lead.id ELSE NULL END), " +
           "COUNT(DISTINCT CASE WHEN h.toStatus = com.axog.crm.enums.LeadStatus.SITE_FINAL THEN h.lead.id ELSE NULL END) " +
           "FROM LeadStatusHistory h WHERE h.changedAt >= :start AND h.changedAt < :end GROUP BY h.changedBy")
    List<Object[]> summarizePerformanceGroupedByEmployee(
        @Param("start") java.time.LocalDateTime start,
        @Param("end") java.time.LocalDateTime end
    );
}
