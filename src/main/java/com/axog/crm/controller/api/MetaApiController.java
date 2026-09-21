package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/meta")
public class MetaApiController {

    @Autowired
    private LeadRepository leadRepo;

    @GetMapping("/districts")
    public ResponseEntity<?> getDistricts() {
        return ResponseEntity.ok(ApiResponse.ok("Success", leadRepo.findDistinctDistricts()));
    }
}
