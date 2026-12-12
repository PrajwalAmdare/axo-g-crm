package com.axog.crm.repository;

import com.axog.crm.entity.ExcelSecurityAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExcelSecurityAlertRepository extends JpaRepository<ExcelSecurityAlert, Long> {

    Page<ExcelSecurityAlert> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<ExcelSecurityAlert> findTop10ByAcknowledgedFalseOrderByCreatedAtDesc();

    long countByAcknowledgedFalse();

    List<ExcelSecurityAlert> findByExportRequestIdOrderByCreatedAtDesc(Long exportRequestId);
}
