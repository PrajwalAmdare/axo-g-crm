package com.axog.crm.repository;

import com.axog.crm.entity.ExcelExportRequest;
import com.axog.crm.enums.ExcelExportStatus;
import com.axog.crm.enums.ExcelExportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ExcelExportRequestRepository extends JpaRepository<ExcelExportRequest, Long> {

    Page<ExcelExportRequest> findAllByOrderByRequestedAtDesc(Pageable pageable);

    Page<ExcelExportRequest> findByStatusOrderByRequestedAtDesc(ExcelExportStatus status, Pageable pageable);

    Page<ExcelExportRequest> findByRequestedByUsernameOrderByRequestedAtDesc(String username, Pageable pageable);

    Page<ExcelExportRequest> findByRequestedByUsernameAndStatusOrderByRequestedAtDesc(
            String username, ExcelExportStatus status, Pageable pageable);

    Optional<ExcelExportRequest> findFirstByRequestedByUsernameAndExportTypeAndExportVariantAndFilterParamsJsonAndStatusOrderByRequestedAtDesc(
            String username,
            ExcelExportType exportType,
            String exportVariant,
            String filterParamsJson,
            ExcelExportStatus status);

    List<ExcelExportRequest> findByRequestedByUsernameAndStatusInOrderByRequestedAtDesc(
            String username, Collection<ExcelExportStatus> statuses);

    long countByStatus(ExcelExportStatus status);

    long countByRequestedByUsernameAndStatus(String username, ExcelExportStatus status);
}
