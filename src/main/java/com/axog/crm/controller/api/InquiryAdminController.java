package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.PublicInquiry;
import com.axog.crm.repository.PublicInquiryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/inquiries")
public class InquiryAdminController {

    @Autowired
    private PublicInquiryRepository repo;

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String pincode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        org.springframework.data.domain.Page<PublicInquiry> pg = repo.findWithFilters(
                status.isEmpty() ? null : status,
                pincode.isEmpty() ? null : pincode,
                PageRequest.of(page, size,
                        Sort.by("createdAt").descending()));

        return ResponseEntity.ok(
                ApiResponse.ok("Success", PagedResponse.from(pg)));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        java.util.Map<String, Long> m = new java.util.LinkedHashMap<>();
        m.put("total", repo.count());
        m.put("pending", repo.countByStatus("PENDING"));
        m.put("converted", repo.countByStatus("CONVERTED"));
        m.put("spam", repo.countByStatus("SPAM"));
        return ResponseEntity.ok(ApiResponse.ok("Success", m));
    }
}
