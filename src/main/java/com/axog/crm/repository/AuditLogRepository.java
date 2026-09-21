package com.axog.crm.repository;

import com.axog.crm.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("SELECT a FROM AuditLog a WHERE " +
                    "(:action IS NULL OR a.action = :action) AND " +
                    "(:entityType IS NULL OR a.entityType = :entityType) AND " +
                    "(:performedBy IS NULL OR " +
                    "  LOWER(a.performedBy) LIKE LOWER(CONCAT('%',:performedBy,'%'))) AND " +
                    "(:from IS NULL OR a.createdAt >= :from) AND " +
                    "(:to IS NULL OR a.createdAt <= :to) " +
                    "ORDER BY a.createdAt DESC")
    Page<AuditLog> findWithFilters(
                    @Param("action") String action,
                    @Param("entityType") String entityType,
            @Param("performedBy") String performedBy,
                    @Param("from") LocalDateTime from,
                    @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT a.action, COUNT(a) FROM AuditLog a GROUP BY a.action")
    List<Object[]> countByAction();

    @Query("SELECT a FROM AuditLog a WHERE " +
                    "a.entityType = 'CONTRACTOR' AND a.entityId = :contractorId " +
                    "ORDER BY a.createdAt DESC")
    List<AuditLog> findByContractorId(@Param("contractorId") Long contractorId);
}
