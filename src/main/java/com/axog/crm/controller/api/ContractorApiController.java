package com.axog.crm.controller.api;

import com.axog.crm.dto.request.BlockRequest;
import com.axog.crm.dto.request.ContractorCreateRequest;
import com.axog.crm.dto.request.GradeUpdateRequest;
import com.axog.crm.dto.request.LazyUpdateRequest;
import com.axog.crm.dto.request.SubscriptionRequest;
import com.axog.crm.dto.request.WarningLevelUpdateRequest;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.service.ContractorService;
import com.axog.crm.service.LeadAssignmentService;
import com.axog.crm.service.PaymentService;
import com.axog.crm.service.ContractorNoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/contractors")
public class ContractorApiController {

    private final ContractorService contractorService;

    @Autowired
    private LeadAssignmentService assignmentService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ContractorNoteService noteService;

    public ContractorApiController(ContractorService contractorService) {
        this.contractorService = contractorService;
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String msg, T data) {
        return ResponseEntity.ok(ApiResponse.ok(msg, data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ContractorResponse>> create(@RequestBody ContractorCreateRequest req) {
        return ok("Contractor created", contractorService.create(req));
    }

    @GetMapping("/notes")
    public ResponseEntity<ApiResponse<List<com.axog.crm.entity.ContractorNote>>> getNotes() {
        return ok(noteService.getAllNotes());
    }

    @PostMapping("/notes")
    public ResponseEntity<ApiResponse<com.axog.crm.entity.ContractorNote>> createNote(@RequestBody Map<String, String> body) {
        String name = body.containsKey("name") ? body.get("name") : body.get("title");
        String description = body.containsKey("description") ? body.get("description") : body.get("message");
        if (name == null || name.trim().isEmpty() || description == null || description.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("name (or title) and description (or message) are required"));
        }
        String targetScope = body.getOrDefault("targetScope", "ALL");
        String targetDistricts = body.getOrDefault("targetDistricts", "ALL");
        String audienceType = body.getOrDefault("audienceType", "ALL");
        return ok("Broadcast sent", noteService.createNote(name, description, targetScope, targetDistricts, audienceType));
    }

    @Autowired
    private com.axog.crm.service.ExcelExportSecurityService excelExportSecurityService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ContractorResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String stateName,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String work,
            @RequestParam(required = false) Boolean hasInterested,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(1, size), 100);
        String resolvedState = (stateName != null && !stateName.trim().isEmpty()) ? stateName : state;
        return ok(contractorService.list(search, resolvedState, district, status, work, hasInterested, fromDate, toDate, page, safeSize));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String stateName,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String work,
            @RequestParam(required = false) Boolean hasInterested,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(required = false) Long requestId) {
        String resolvedState = (stateName != null && !stateName.trim().isEmpty()) ? stateName : state;
        com.axog.crm.service.ExcelExportSecurityService.ExportDownloadResult result =
                excelExportSecurityService.handleDirectContractorExport(
                        search, resolvedState, district, status, work, hasInterested, fromDate, toDate, requestId);
        return xlsxDownloadResponse(result.getBytes(), result.getFilename());
    }

    @GetMapping({"/export/emails", "/export-emails"})
    public ResponseEntity<byte[]> exportEmailsExcel(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String stateName,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String work,
            @RequestParam(required = false) Boolean hasInterested,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "true") boolean uniqueOnly,
            @RequestParam(required = false) Long requestId) {
        String resolvedState = (stateName != null && !stateName.trim().isEmpty()) ? stateName : state;
        com.axog.crm.service.ExcelExportSecurityService.ExportDownloadResult result =
                excelExportSecurityService.handleDirectContractorEmailsExport(
                        search, resolvedState, district, status, work, hasInterested, fromDate, toDate, uniqueOnly, requestId);
        return xlsxDownloadResponse(result.getBytes(), result.getFilename());
    }

    private ResponseEntity<byte[]> xlsxDownloadResponse(byte[] bytes, String filename) {
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", filename);
        headers.setCacheControl("no-store");
        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStats() {
        return ok(contractorService.getStats());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContractorResponse>> getById(@PathVariable Long id) {
        return ok(contractorService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ContractorResponse>> update(@PathVariable Long id, @RequestBody ContractorCreateRequest req) {
        return ok("Contractor updated", contractorService.update(id, req));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<ContractorResponse>> approve(@PathVariable Long id) {
        return ok("Contractor approved", contractorService.approve(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<ContractorResponse>> reject(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        return ok("Contractor rejected", contractorService.reject(id, payload.get("reason")));
    }

    @PutMapping("/{id}/not-register")
    public ResponseEntity<ApiResponse<ContractorResponse>> notRegister(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        return ok("Contractor marked as not registered", contractorService.markNotRegistered(id, payload.get("reason")));
    }

    @PutMapping("/{id}/grade")
    public ResponseEntity<ApiResponse<ContractorResponse>> updateGrade(@PathVariable Long id, @RequestBody GradeUpdateRequest req) {
        return ok("Grade updated", contractorService.updateGrade(id, req));
    }

    @PutMapping("/{id}/block")
    public ResponseEntity<ApiResponse<ContractorResponse>> block(@PathVariable Long id, @RequestBody BlockRequest req) {
        return ok("Contractor blocked", contractorService.block(id, req));
    }

    @PutMapping("/{id}/unblock")
    public ResponseEntity<ApiResponse<ContractorResponse>> unblock(@PathVariable Long id) {
        return ok("Contractor unblocked", contractorService.unblock(id));
    }

    @PutMapping("/{id}/lazy-profile")
    public ResponseEntity<ApiResponse<ContractorResponse>> markLazyProfile(@PathVariable Long id) {
        return ok("Profile marked as lazy", contractorService.markLazyProfile(id));
    }

    @PutMapping("/{id}/lazy")
    public ResponseEntity<ApiResponse<ContractorResponse>> updateLazyStatus(
            @PathVariable Long id,
            @RequestBody(required = false) LazyUpdateRequest req,
            @RequestParam(name = "isLazy", required = false) Boolean isLazyParam) {
        if (id == null || id <= 0) {
            throw new BadRequestException("Invalid contractor id");
        }
        Boolean lazy = null;
        if (req != null && req.getIsLazy() != null) {
            lazy = req.getIsLazy();
        } else if (isLazyParam != null) {
            lazy = isLazyParam;
        } else {
            throw new BadRequestException("isLazy field is required in request body or query parameter");
        }
        return ok("Contractor lazy status updated", contractorService.setLazyStatus(id, lazy));
    }

    @PatchMapping("/{id}/lazy")
    public ResponseEntity<ApiResponse<ContractorResponse>> patchLazyStatus(
            @PathVariable Long id,
            @RequestBody(required = false) LazyUpdateRequest req,
            @RequestParam(name = "isLazy", required = false) Boolean isLazyParam) {
        return updateLazyStatus(id, req, isLazyParam);
    }

    @PutMapping(value = {"/{id}/warning", "/{id}/warning-level"})
    public ResponseEntity<ApiResponse<ContractorResponse>> updateWarningLevel(
            @PathVariable Long id,
            @RequestBody(required = false) WarningLevelUpdateRequest req,
            @RequestParam(name = "warningLevel", required = false) Integer warningLevelParam,
            @RequestParam(name = "level", required = false) Integer levelParam,
            @RequestParam(name = "reason", required = false) String reasonParam) {
        if (id == null || id <= 0) {
            throw new BadRequestException("Invalid contractor id");
        }
        Integer level = null;
        String reason = null;
        if (req != null && req.getWarningLevel() != null) {
            level = req.getWarningLevel();
            reason = req.getReason();
        } else if (warningLevelParam != null) {
            level = warningLevelParam;
            reason = reasonParam;
        } else if (levelParam != null) {
            level = levelParam;
            reason = reasonParam;
        } else {
            throw new BadRequestException("warningLevel field is required in request body or query parameter");
        }
        if (level < 0 || level > 3) {
            throw new BadRequestException("warningLevel must be between 0 and 3");
        }
        String msg = (level == 0) ? "Contractor warning cleared" : "Contractor warning level updated to " + level;
        return ok(msg, contractorService.updateWarningLevel(id, level, reason));
    }

    @PatchMapping(value = {"/{id}/warning", "/{id}/warning-level"})
    public ResponseEntity<ApiResponse<ContractorResponse>> patchWarningLevel(
            @PathVariable Long id,
            @RequestBody(required = false) WarningLevelUpdateRequest req,
            @RequestParam(name = "warningLevel", required = false) Integer warningLevelParam,
            @RequestParam(name = "level", required = false) Integer levelParam,
            @RequestParam(name = "reason", required = false) String reasonParam) {
        return updateWarningLevel(id, req, warningLevelParam, levelParam, reasonParam);
    }

    @PutMapping("/{id}/subscription")
    public ResponseEntity<ApiResponse<ContractorResponse>> activateSubscription(@PathVariable Long id, @RequestBody SubscriptionRequest req) {
        return ok("Subscription activated", contractorService.activateSubscription(id, req));
    }

    // Admin payment/leads hold toggle (Point #13)
    @PutMapping("/{id}/leads-hold")
    public ResponseEntity<ApiResponse<ContractorResponse>> updateLeadsHold(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> body) {
        boolean onHold = body != null && body.get("leadsOnHold") != null
                && Boolean.parseBoolean(String.valueOf(body.get("leadsOnHold")));
        String reason = body != null && body.get("reason") != null ? String.valueOf(body.get("reason")) : null;
        return ok(onHold ? "Leads placed on hold" : "Leads hold released",
                contractorService.setLeadsHold(id, onHold, reason));
    }

    // Admin-only Site Final toggle on assignment (Point #18)
    @PutMapping("/assignments/{assignmentId}/site-final")
    public ResponseEntity<ApiResponse<AssignmentResponse>> markAssignmentSiteFinal(
            @PathVariable Long assignmentId,
            @RequestBody(required = false) Map<String, Object> body) {
        boolean siteFinal = body == null || body.get("siteFinal") == null
                || Boolean.parseBoolean(String.valueOf(body.get("siteFinal")));
        String note = body != null && body.get("note") != null ? String.valueOf(body.get("note")) : null;
        return ok(siteFinal ? "Lead marked as Site Final" : "Site Final removed",
                assignmentService.adminMarkSiteFinal(assignmentId, siteFinal, note));
    }

    // Supports both /membership (Postman/original) and /free-year paths
    @GetMapping("/{id}/subscriptions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSubscriptionHistory(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Success", contractorService.getSubscriptionHistory(id)));
    }

    // GET /api/admin/contractors/{id}/assignments — Contractor's full lead assignment history
    @GetMapping("/{id}/assignments")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getAssignments(@PathVariable Long id) {
        return ok(assignmentService.getAssignmentsForContractor(id));
    }

    // POST /api/admin/contractors/{id}/payment/create — Admin creates Razorpay order on behalf of contractor
    @PostMapping("/{id}/payment/create")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPaymentOrder(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            String plan = body.get("plan");
            if (plan == null || plan.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("plan is required"));
            }
            Map<String, Object> result = paymentService.createOrder(id, plan);
            return ok("Order created", result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // GET /api/admin/contractors/{id}/payment/history — Admin views contractor's payment records
    @GetMapping("/{id}/payment/history")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPaymentHistory(@PathVariable Long id) {
        return ok(paymentService.getHistory(id));
    }

    @PostMapping("/{id}/documents")
    public ResponseEntity<ApiResponse<ContractorResponse>> updateDocuments(
            @PathVariable Long id,
            @RequestParam(value = "aadharImage", required = false) MultipartFile aadhar,
            @RequestParam(value = "aadharBackImage", required = false) MultipartFile aadharBack,
            @RequestParam(value = "electricBillImage", required = false) MultipartFile bill,
            @RequestParam(value = "profileImage", required = false) MultipartFile profile) {
        return ok("Documents updated", contractorService.updateDocuments(id, aadhar, aadharBack, bill, profile));
    }
}
