package com.axog.crm.service;

import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.response.BulkUploadResponse;
import com.axog.crm.entity.Lead;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.repository.LeadRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LeadBulkUploadService {

    private final LeadRepository leadRepository;
    private final Validator validator;

    public LeadBulkUploadService(LeadRepository leadRepository) {
        this.leadRepository = leadRepository;
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    public BulkUploadResponse processFile(MultipartFile file) throws Exception {
        BulkUploadResponse response = new BulkUploadResponse();
        List<Lead> toSave = new ArrayList<>();
        Set<String> seenMobiles = new java.util.HashSet<>();
        Set<String> seenAltMobiles = new java.util.HashSet<>();

        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);

            for (Row row : sheet) {
                int excelRowNum = row.getRowNum() + 1; // 1-based for user-facing error
                if (row.getRowNum() == 0) continue;    // skip header
                if (isRowEmpty(row)) continue;

                LeadCreateRequest req = mapRowToRequest(row);

                Set<ConstraintViolation<LeadCreateRequest>> violations = validator.validate(req);
                if (!violations.isEmpty()) {
                    String reason = violations.stream()
                            .map(ConstraintViolation::getMessage)
                            .collect(Collectors.joining(", "));
                    response.getFailedRows().add(
                            new BulkUploadResponse.RowError(excelRowNum, reason));
                    continue;
                }

                // Validate English-only fields
                String englishError = validateEnglishFields(req.getCustomerName(), req.getAddress(), req.getDistrict(), req.getState(),
                        req.getConstructionWork(), req.getBudget(), req.getNote(), req.getArea(), req.getWorkArea(), req.getAlternativeMobile());
                if (englishError != null) {
                    response.getFailedRows().add(
                            new BulkUploadResponse.RowError(excelRowNum, englishError));
                    continue;
                }

                // Validate duplicate mobile numbers
                if (req.getMobile() != null && !req.getMobile().trim().isEmpty()) {
                    String mobile = req.getMobile().trim();
                    if (seenMobiles.contains(mobile)) {
                        response.getFailedRows().add(
                                new BulkUploadResponse.RowError(excelRowNum, "Duplicate mobile number '" + mobile + "' in the uploaded file"));
                        continue;
                    }
                    if (leadRepository.existsByMobile(mobile)) {
                        response.getFailedRows().add(
                                new BulkUploadResponse.RowError(excelRowNum, "Lead with mobile number '" + mobile + "' already exists in the system"));
                        continue;
                    }
                    seenMobiles.add(mobile);
                }

                // Validate duplicate alternative mobile numbers
                if (req.getAlternativeMobile() != null && !req.getAlternativeMobile().trim().isEmpty()) {
                    String altMobile = req.getAlternativeMobile().trim();
                    if (seenAltMobiles.contains(altMobile)) {
                        response.getFailedRows().add(
                                new BulkUploadResponse.RowError(excelRowNum, "Duplicate alternative mobile number '" + altMobile + "' in the uploaded file"));
                        continue;
                    }
                    if (leadRepository.existsByAlternativeMobile(altMobile)) {
                        response.getFailedRows().add(
                                new BulkUploadResponse.RowError(excelRowNum, "Lead with alternative mobile number '" + altMobile + "' already exists in the system"));
                        continue;
                    }
                    seenAltMobiles.add(altMobile);
                }

                toSave.add(mapToEntity(req));
            }
        }

        if (!toSave.isEmpty()) {
            leadRepository.saveAll(toSave);
        }

        response.setSuccessCount(toSave.size());
        response.setFailCount(response.getFailedRows().size());
        return response;
    }

    private LeadCreateRequest mapRowToRequest(Row row) {
        LeadCreateRequest req = new LeadCreateRequest();
        req.setCustomerName(getCell(row, 0));
        req.setMobile(getCell(row, 1));
        req.setAlternativeMobile(getCell(row, 2));
        req.setAddress(getCell(row, 3));
        req.setPincode(getCell(row, 4));
        req.setDistrict(getCell(row, 5));
        req.setState(getCell(row, 6));
        req.setConstructionWork(getCell(row, 7));
        req.setBudget(getCell(row, 8));
        req.setArea(getCell(row, 9));
        req.setSource("BULK_UPLOAD");
        req.setStatus(LeadStatus.HOT);
        return req;
    }

    private Lead mapToEntity(LeadCreateRequest req) {
        Lead lead = new Lead();
        lead.setCustomerName(req.getCustomerName());
        lead.setMobile(req.getMobile());
        lead.setAlternativeMobile(req.getAlternativeMobile());
        String cleanDist = com.axog.crm.util.AddressSanitizer.cleanDistrictName(req.getDistrict());
        lead.setDistrict(cleanDist);
        lead.setAddress(com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(req.getAddress(), cleanDist));
        lead.setPincode(req.getPincode());
        lead.setState(req.getState());
        lead.setConstructionWork(req.getConstructionWork());
        lead.setBudget(req.getBudget());
        lead.setArea(com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(req.getArea(), cleanDist));
        lead.setSource(req.getSource());
        lead.setStatus(req.getStatus());
        return lead;
    }

    private String getCell(Row row, int idx) {
        Cell cell = row.getCell(idx);
        if (cell == null) return null;
        cell.setCellType(CellType.STRING);
        String val = cell.getStringCellValue();
        return val == null || val.trim().isEmpty() ? null : val.trim();
    }

    private boolean isRowEmpty(Row row) {
        for (int i = 0; i < 10; i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK
                    && !cell.toString().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String validateEnglishFields(String... inputs) {
        if (inputs == null) return null;
        java.util.regex.Pattern indic = java.util.regex.Pattern
                .compile("[\\u0600-\\u06FF\\u0900-\\u0D7F]");
        for (String s : inputs) {
            if (s != null && !s.trim().isEmpty()) {
                if (indic.matcher(s).find()) {
                    return "Information must be entered in English only. " +
                           "Marathi/Hindi or other regional languages are not allowed.";
                }
            }
        }
        return null;
    }
}
