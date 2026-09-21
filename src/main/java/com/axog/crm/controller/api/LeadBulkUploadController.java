package com.axog.crm.controller.api;

import com.axog.crm.dto.response.BulkUploadResponse;
import com.axog.crm.service.LeadBulkUploadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/public")
public class LeadBulkUploadController {

    private final LeadBulkUploadService bulkUploadService;

    public LeadBulkUploadController(LeadBulkUploadService bulkUploadService) {
        this.bulkUploadService = bulkUploadService;
    }

    @PostMapping("/bulk-upload")
    public BulkUploadResponse bulkUpload(@RequestParam("file") MultipartFile file) throws Exception {
        return bulkUploadService.processFile(file);
    }
}
