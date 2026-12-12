package com.axog.crm.controller.api;

import com.axog.crm.dto.request.ExcelExportRequestCreateDto;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.ExcelExportRequestResponse;
import com.axog.crm.dto.response.ExcelSecurityAlertResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.service.ExcelExportSecurityService;
import com.axog.crm.service.ExcelExportSecurityService.ExportDownloadResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * Security controller managing 30-minute delayed Excel exports and
 * permanent, non-deletable Superadmin security reminder alerts.
 *
 * Intentionally exposes NO delete endpoints so export history and
 * Superadmin reminder messages cannot be erased.
 */
@RestController
@RequestMapping("/api/admin/excel-exports")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
public class ExcelExportApiController {

    private final ExcelExportSecurityService securityService;

    public ExcelExportApiController(ExcelExportSecurityService securityService) {
        this.securityService = securityService;
    }

    @PostMapping("/request")
    public ResponseEntity<ApiResponse<ExcelExportRequestResponse>> requestExport(
            @Valid @RequestBody ExcelExportRequestCreateDto dto) {
        ExcelExportRequestResponse res = securityService.requestExport(
                dto.getExportType(), dto.getExportVariant(), dto.getFilters());
        String msg = res.isUnlocked()
                ? "Excel export is ready to download."
                : "Excel export queued. Download unlocks in " + res.getDelayMinutes()
                        + " minutes and Superadmin has been notified.";
        return ResponseEntity.ok(ApiResponse.ok(msg, res));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ExcelExportRequestResponse>>> listRequests(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Success", securityService.listRequests(status, page, size)));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok("Success", securityService.getSummary()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExcelExportRequestResponse>> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Success", securityService.getRequestById(id)));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        ExportDownloadResult result = securityService.downloadExport(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", result.getFilename());
        headers.setCacheControl("no-store");
        return ResponseEntity.ok().headers(headers).body(result.getBytes());
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<ExcelExportRequestResponse>> reject(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ResponseEntity.ok(ApiResponse.ok("Excel download request blocked", securityService.rejectRequest(id, reason)));
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<ExcelSecurityAlertResponse>>> listAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Success", securityService.listAlerts(page, size)));
    }

    @PostMapping("/alerts/{alertId}/acknowledge")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<ExcelSecurityAlertResponse>> acknowledgeAlert(@PathVariable Long alertId) {
        return ResponseEntity.ok(ApiResponse.ok("Reminder acknowledged", securityService.acknowledgeAlert(alertId)));
    }
}
