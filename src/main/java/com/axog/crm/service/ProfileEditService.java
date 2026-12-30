package com.axog.crm.service;

import com.axog.crm.dto.request.ProfileEditSubmissionRequest;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.dto.response.ProfileEditRequestResponse;
import com.axog.crm.dto.response.ProfileHistoryResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.ProfileEditRequest;
import com.axog.crm.entity.ProfileHistory;
import com.axog.crm.enums.ProfileEditStatus;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.ProfileEditRequestRepository;
import com.axog.crm.repository.ProfileHistoryRepository;
import com.axog.crm.util.AddressSanitizer;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ProfileEditService {

    private static final Logger log = LoggerFactory.getLogger(ProfileEditService.class);

    private final ProfileEditRequestRepository editRequestRepo;
    private final ProfileHistoryRepository historyRepo;
    private final ContractorRepository contractorRepo;
    private final AuditLogService audit;
    private final ObjectMapper objectMapper;

    @Autowired
    public ProfileEditService(ProfileEditRequestRepository editRequestRepo,
                              ProfileHistoryRepository historyRepo,
                              ContractorRepository contractorRepo,
                              AuditLogService audit,
                              ObjectMapper objectMapper) {
        this.editRequestRepo = editRequestRepo;
        this.historyRepo = historyRepo;
        this.contractorRepo = contractorRepo;
        this.audit = audit;
        this.objectMapper = objectMapper;
    }

    // ───────────────── SUBMIT PROFILE EDIT REQUEST (CONTRACTOR API) ─────────────────
    @Transactional
    public ProfileEditRequestResponse submitEditRequest(Long contractorId, ProfileEditSubmissionRequest req) {
        if (contractorId == null) {
            throw new BadRequestException("Contractor ID is required");
        }
        Contractor c = contractorRepo.findById(contractorId)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", contractorId));

        if (req == null) {
            throw new BadRequestException("Edit request body cannot be empty");
        }

        validateEnglishOnly(req.getContractorName(), req.getFirmName(), req.getHomeAddress(),
                req.getOfficeAddress(), req.getArea(), req.getLandmark(), req.getWorkCategories());

        // 1. Capture old profile snapshot server-side
        Map<String, Object> oldMap = new LinkedHashMap<>();
        oldMap.put("contractorName", c.getContractorName());
        oldMap.put("firmName", c.getFirmName());
        oldMap.put("mobile", c.getMobile());
        oldMap.put("altMobile", c.getAltMobile());
        oldMap.put("email", c.getEmail());
        oldMap.put("homeAddress", c.getHomeAddress());
        oldMap.put("officeAddress", c.getOfficeAddress());
        oldMap.put("area", c.getArea());
        oldMap.put("landmark", c.getLandmark());
        oldMap.put("workCategories", c.getWorkCategories());
        oldMap.put("gstNumber", c.getGstNumber());
        oldMap.put("workingPattern", c.getWorkingPattern());
        oldMap.put("experienceYears", c.getExperienceYears());
        oldMap.put("pincode", c.getPincode());
        oldMap.put("district", c.getDistrict());
        oldMap.put("state", c.getState());
        oldMap.put("servicePincodes", c.getServicePincodes());
        oldMap.put("serviceDistricts", c.getServiceDistricts());
        oldMap.put("latitude", c.getLatitude());
        oldMap.put("longitude", c.getLongitude());

        // 2. Build new values map with input validation and address sanitization
        String targetDistrict = (req.getDistrict() != null && !req.getDistrict().trim().isEmpty())
                ? AddressSanitizer.cleanDistrictName(req.getDistrict())
                : c.getDistrict();
        String targetState = (req.getState() != null && !req.getState().trim().isEmpty())
                ? req.getState().trim()
                : c.getState();
        String targetPincode = (req.getPincode() != null && !req.getPincode().trim().isEmpty())
                ? req.getPincode().trim()
                : c.getPincode();

        Map<String, Object> newMap = new LinkedHashMap<>();
        boolean hasChange = false;

        if (req.getContractorName() != null && !req.getContractorName().trim().isEmpty()) {
            newMap.put("contractorName", req.getContractorName().trim());
            hasChange = true;
        }
        if (req.getFirmName() != null) {
            newMap.put("firmName", req.getFirmName().trim());
            hasChange = true;
        }
        if (req.getMobile() != null && !req.getMobile().trim().isEmpty()) {
            String cleanMob = normalizeDigits(req.getMobile());
            if (!cleanMob.equals(c.getMobile())
                    && (!contractorRepo.findAllByMobile(cleanMob).isEmpty()
                    || contractorRepo.findByAltMobile(cleanMob).isPresent())) {
                throw new BadRequestException("Mobile number '" + cleanMob + "' is already registered by another contractor");
            }
            newMap.put("mobile", cleanMob);
            hasChange = true;
        }
        if (req.getAltMobile() != null && !req.getAltMobile().trim().isEmpty()) {
            String cleanAlt = normalizeDigits(req.getAltMobile());
            if (!cleanAlt.equals(c.getAltMobile()) && contractorRepo.findByAltMobile(cleanAlt).isPresent()) {
                throw new BadRequestException("WhatsApp number '" + cleanAlt + "' is already registered by another contractor");
            }
            newMap.put("altMobile", cleanAlt);
            hasChange = true;
        }
        if (req.getEmail() != null) {
            newMap.put("email", req.getEmail().trim());
            hasChange = true;
        }
        if (req.getHomeAddress() != null) {
            String sanitizedHome = AddressSanitizer.sanitizeStreetAddress(
                    req.getHomeAddress(), targetDistrict, targetState, targetPincode);
            newMap.put("homeAddress", sanitizedHome);
            hasChange = true;
        }
        if (req.getOfficeAddress() != null) {
            String sanitizedOffice = AddressSanitizer.sanitizeStreetAddress(
                    req.getOfficeAddress(), targetDistrict, targetState, targetPincode);
            newMap.put("officeAddress", sanitizedOffice);
            hasChange = true;
        }
        if (req.getPincode() != null && !req.getPincode().trim().isEmpty()) {
            newMap.put("pincode", targetPincode);
            hasChange = true;
        }
        if (req.getDistrict() != null && !req.getDistrict().trim().isEmpty()) {
            newMap.put("district", targetDistrict);
            hasChange = true;
        }
        if (req.getState() != null && !req.getState().trim().isEmpty()) {
            newMap.put("state", targetState);
            hasChange = true;
        }
        if (req.getServiceDistricts() != null) {
            newMap.put("serviceDistricts", AddressSanitizer.normalizeDistrictsList(req.getServiceDistricts()));
            hasChange = true;
        }
        if (req.getServicePincodes() != null) {
            newMap.put("servicePincodes", req.getServicePincodes().trim());
            hasChange = true;
        }
        if (req.getArea() != null) {
            newMap.put("area", AddressSanitizer.deduplicateCityDistrict(req.getArea().trim(), targetDistrict));
            hasChange = true;
        }
        if (req.getLatitude() != null && req.getLongitude() != null) {
            newMap.put("latitude", req.getLatitude());
            newMap.put("longitude", req.getLongitude());
            hasChange = true;
        }
        if (req.getLandmark() != null) {
            newMap.put("landmark", req.getLandmark().trim());
            hasChange = true;
        }
        if (req.getWorkCategories() != null && !req.getWorkCategories().trim().isEmpty()) {
            newMap.put("workCategories", req.getWorkCategories().trim());
            hasChange = true;
        }
        if (req.getGstNumber() != null) {
            newMap.put("gstNumber", req.getGstNumber().trim());
            hasChange = true;
        }
        if (req.getWorkingPattern() != null) {
            newMap.put("workingPattern", req.getWorkingPattern().trim());
            hasChange = true;
        }
        if (req.getExperienceYears() != null) {
            newMap.put("experienceYears", req.getExperienceYears());
            hasChange = true;
        }

        if (!hasChange) {
            throw new BadRequestException("At least one field must be provided to submit a profile edit request");
        }

        String oldJson;
        String newJson;
        try {
            oldJson = objectMapper.writeValueAsString(oldMap);
            newJson = objectMapper.writeValueAsString(newMap);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize profile data to JSON", e);
        }

        // 3. Persist PENDING ProfileEditRequest without modifying live contractor profile
        ProfileEditRequest editRequest = ProfileEditRequest.builder()
                .contractorId(contractorId)
                .oldData(oldJson)
                .newData(newJson)
                .status(ProfileEditStatus.PENDING)
                .build();

        ProfileEditRequest saved = editRequestRepo.save(editRequest);
        audit.log("PROFILE_EDIT_SUBMITTED", "CONTRACTOR", contractorId,
                null, "Request #" + saved.getId() + " submitted", "Pending admin review");

        log.info("Profile edit request #{} created for contractor #{}", saved.getId(), contractorId);
        return ProfileEditRequestResponse.from(saved, objectMapper);
    }

    // ───────────────── LIST EDIT REQUESTS (ADMIN API) ─────────────────
    @Transactional(readOnly = true)
    public PagedResponse<ProfileEditRequestResponse> listRequests(String statusStr, Long contractorId, int page, int size) {
        ProfileEditStatus status = null;
        if (statusStr != null && !statusStr.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusStr.trim())) {
            try {
                status = ProfileEditStatus.valueOf(statusStr.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid status: " + statusStr + ". Allowed: PENDING, APPROVED, REJECTED, ALL");
            }
        }

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
        Page<ProfileEditRequest> paged = editRequestRepo.findWithFilters(status, contractorId, pageable);

        return PagedResponse.from(paged.map(r -> ProfileEditRequestResponse.from(r, objectMapper)));
    }

    // ───────────────── GET SINGLE REQUEST ─────────────────
    @Transactional(readOnly = true)
    public ProfileEditRequestResponse getRequestById(Long id) {
        ProfileEditRequest r = editRequestRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ProfileEditRequest", "id", id));
        return ProfileEditRequestResponse.from(r, objectMapper);
    }

    // ───────────────── GET CONTRACTOR'S ACTIVE PENDING REQUEST ─────────────────
    @Transactional(readOnly = true)
    public ProfileEditRequestResponse getPendingRequestForContractor(Long contractorId) {
        return editRequestRepo.findFirstByContractorIdAndStatusOrderByCreatedAtDesc(
                        contractorId, ProfileEditStatus.PENDING)
                .map(r -> ProfileEditRequestResponse.from(r, objectMapper))
                .orElse(null);
    }

    // ───────────────── APPROVE EDIT REQUEST (ADMIN API) ─────────────────
    @Transactional
    public ProfileEditRequestResponse approveRequest(Long requestId, String adminUsername) {
        ProfileEditRequest request = editRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("ProfileEditRequest", "id", requestId));

        if (request.getStatus() != ProfileEditStatus.PENDING) {
            throw new BadRequestException("Request #" + requestId + " is already " + request.getStatus() + " and cannot be approved");
        }

        Contractor c = contractorRepo.findById(request.getContractorId())
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", request.getContractorId()));

        String reviewer = (adminUsername != null && !adminUsername.trim().isEmpty()) ? adminUsername.trim() : "ADMIN";

        // 1. Snapshot old profile before applying changes and save to profile_history
        Map<String, Object> oldSnapshot = captureFullProfileSnapshot(c);
        String snapshotJson;
        try {
            snapshotJson = objectMapper.writeValueAsString(oldSnapshot);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize profile snapshot", e);
        }

        ProfileHistory history = ProfileHistory.builder()
                .contractorId(c.getId())
                .profileEditRequestId(requestId)
                .profileSnapshot(snapshotJson)
                .changedBy(reviewer)
                .build();
        historyRepo.save(history);

        // 2. Parse new_data and apply approved changes to the live contractor profile
        try {
            Map<String, Object> newValues = objectMapper.readValue(request.getNewData(), new TypeReference<Map<String, Object>>() {});
            applyNewDataToContractor(c, newValues);
            contractorRepo.save(c);
        } catch (Exception e) {
            throw new RuntimeException("Failed to apply new profile data to contractor: " + e.getMessage(), e);
        }

        // 3. Mark request as APPROVED
        request.setStatus(ProfileEditStatus.APPROVED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        ProfileEditRequest saved = editRequestRepo.save(request);

        audit.log("PROFILE_EDIT_APPROVED", "CONTRACTOR", c.getId(),
                "PENDING", "APPROVED", "Approved by " + reviewer + " (Request #" + requestId + ")");

        log.info("Profile edit request #{} approved for contractor #{} by {}", requestId, c.getId(), reviewer);
        return ProfileEditRequestResponse.from(saved, objectMapper);
    }

    // ───────────────── REJECT EDIT REQUEST (ADMIN API) ─────────────────
    @Transactional
    public ProfileEditRequestResponse rejectRequest(Long requestId, String reason, String adminUsername) {
        ProfileEditRequest request = editRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("ProfileEditRequest", "id", requestId));

        if (request.getStatus() != ProfileEditStatus.PENDING) {
            throw new BadRequestException("Request #" + requestId + " is already " + request.getStatus() + " and cannot be rejected");
        }

        String reviewer = (adminUsername != null && !adminUsername.trim().isEmpty()) ? adminUsername.trim() : "ADMIN";

        request.setStatus(ProfileEditStatus.REJECTED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        request.setRejectionReason(reason != null && !reason.trim().isEmpty() ? reason.trim() : "Rejected by admin");

        ProfileEditRequest saved = editRequestRepo.save(request);

        audit.log("PROFILE_EDIT_REJECTED", "CONTRACTOR", request.getContractorId(),
                "PENDING", "REJECTED", request.getRejectionReason());

        log.info("Profile edit request #{} rejected for contractor #{} by {}", requestId, request.getContractorId(), reviewer);
        return ProfileEditRequestResponse.from(saved, objectMapper);
    }

    // ───────────────── GET PROFILE HISTORY FOR CONTRACTOR ─────────────────
    @Transactional(readOnly = true)
    public List<ProfileHistoryResponse> getHistoryForContractor(Long contractorId) {
        List<ProfileHistory> list = historyRepo.findByContractorIdOrderByCreatedAtDesc(contractorId);
        List<ProfileHistoryResponse> res = new ArrayList<>();
        for (ProfileHistory h : list) {
            res.add(ProfileHistoryResponse.from(h, objectMapper));
        }
        return res;
    }

    // ───────────────── HELPERS ─────────────────
    private Map<String, Object> captureFullProfileSnapshot(Contractor c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("contractorName", c.getContractorName());
        m.put("firmName", c.getFirmName());
        m.put("mobile", c.getMobile());
        m.put("altMobile", c.getAltMobile());
        m.put("email", c.getEmail());
        m.put("homeAddress", c.getHomeAddress());
        m.put("officeAddress", c.getOfficeAddress());
        m.put("area", c.getArea());
        m.put("landmark", c.getLandmark());
        m.put("pincode", c.getPincode());
        m.put("district", c.getDistrict());
        m.put("state", c.getState());
        m.put("servicePincodes", c.getServicePincodes());
        m.put("serviceDistricts", c.getServiceDistricts());
        m.put("latitude", c.getLatitude());
        m.put("longitude", c.getLongitude());
        m.put("workCategories", c.getWorkCategories());
        m.put("workingPattern", c.getWorkingPattern());
        m.put("experienceYears", c.getExperienceYears());
        m.put("gstNumber", c.getGstNumber());
        m.put("grade", c.getGrade());
        m.put("gradeLabel", c.getGradeLabel());
        m.put("isLazy", c.getIsLazy());
        m.put("warningLevel", c.getWarningLevel());
        m.put("packagePlan", c.getPackagePlan() != null ? c.getPackagePlan().name() : null);
        m.put("status", c.getStatus() != null ? c.getStatus().name() : null);
        m.put("snapshotTakenAt", LocalDateTime.now().toString());
        return m;
    }

    private void applyNewDataToContractor(Contractor c, Map<String, Object> newValues) {
        if (newValues == null) return;
        if (newValues.containsKey("contractorName") && newValues.get("contractorName") != null) {
            c.setContractorName(String.valueOf(newValues.get("contractorName")).trim());
        }
        if (newValues.containsKey("firmName") && newValues.get("firmName") != null) {
            c.setFirmName(String.valueOf(newValues.get("firmName")).trim());
        }
        if (newValues.containsKey("mobile") && newValues.get("mobile") != null) {
            c.setMobile(normalizeDigits(String.valueOf(newValues.get("mobile"))));
        }
        if (newValues.containsKey("altMobile") && newValues.get("altMobile") != null) {
            c.setAltMobile(normalizeDigits(String.valueOf(newValues.get("altMobile"))));
        }
        if (newValues.containsKey("email") && newValues.get("email") != null) {
            c.setEmail(String.valueOf(newValues.get("email")).trim());
        }
        if (newValues.containsKey("pincode") && newValues.get("pincode") != null) {
            c.setPincode(String.valueOf(newValues.get("pincode")).trim());
        }
        if (newValues.containsKey("district") && newValues.get("district") != null) {
            c.setDistrict(AddressSanitizer.cleanDistrictName(String.valueOf(newValues.get("district")).trim()));
        }
        if (newValues.containsKey("state") && newValues.get("state") != null) {
            c.setState(String.valueOf(newValues.get("state")).trim());
        }
        if (newValues.containsKey("serviceDistricts") && newValues.get("serviceDistricts") != null) {
            c.setServiceDistricts(AddressSanitizer.normalizeDistrictsList(String.valueOf(newValues.get("serviceDistricts")).trim()));
        }
        if (newValues.containsKey("servicePincodes") && newValues.get("servicePincodes") != null) {
            c.setServicePincodes(String.valueOf(newValues.get("servicePincodes")).trim());
        }
        if (newValues.containsKey("homeAddress") && newValues.get("homeAddress") != null) {
            String raw = String.valueOf(newValues.get("homeAddress")).trim();
            c.setHomeAddress(AddressSanitizer.sanitizeStreetAddress(raw, c.getDistrict(), c.getState(), c.getPincode()));
        }
        if (newValues.containsKey("officeAddress") && newValues.get("officeAddress") != null) {
            String raw = String.valueOf(newValues.get("officeAddress")).trim();
            c.setOfficeAddress(AddressSanitizer.sanitizeStreetAddress(raw, c.getDistrict(), c.getState(), c.getPincode()));
        }
        if (newValues.containsKey("area") && newValues.get("area") != null) {
            c.setArea(AddressSanitizer.deduplicateCityDistrict(String.valueOf(newValues.get("area")).trim(), c.getDistrict()));
        }
        if (newValues.containsKey("latitude") && newValues.get("latitude") != null) {
            try {
                c.setLatitude(new java.math.BigDecimal(String.valueOf(newValues.get("latitude")).trim()));
            } catch (Exception ignored) {}
        }
        if (newValues.containsKey("longitude") && newValues.get("longitude") != null) {
            try {
                c.setLongitude(new java.math.BigDecimal(String.valueOf(newValues.get("longitude")).trim()));
            } catch (Exception ignored) {}
        }
        if (newValues.containsKey("landmark") && newValues.get("landmark") != null) {
            c.setLandmark(String.valueOf(newValues.get("landmark")).trim());
        }
        if (newValues.containsKey("workCategories") && newValues.get("workCategories") != null) {
            c.setWorkCategories(String.valueOf(newValues.get("workCategories")).trim());
        }
        if (newValues.containsKey("gstNumber") && newValues.get("gstNumber") != null) {
            c.setGstNumber(String.valueOf(newValues.get("gstNumber")).trim());
        }
        if (newValues.containsKey("workingPattern") && newValues.get("workingPattern") != null) {
            c.setWorkingPattern(String.valueOf(newValues.get("workingPattern")).trim());
        }
        if (newValues.containsKey("experienceYears") && newValues.get("experienceYears") != null) {
            try {
                c.setExperienceYears(Integer.parseInt(String.valueOf(newValues.get("experienceYears")).trim()));
            } catch (NumberFormatException ignored) {}
        }
    }

    private String normalizeDigits(String raw) {
        if (raw == null) return "";
        String d = raw.trim().replaceAll("\\D", "");
        if (d.startsWith("91") && d.length() == 12) {
            d = d.substring(2);
        } else if (d.startsWith("0") && d.length() == 11) {
            d = d.substring(1);
        }
        return d;
    }

    private void validateEnglishOnly(String... inputs) {
        if (inputs == null) return;
        java.util.regex.Pattern indic = java.util.regex.Pattern
                .compile("[\\u0600-\\u06FF\\u0900-\\u0D7F]");
        for (String s : inputs) {
            if (s != null && !s.trim().isEmpty()) {
                if (indic.matcher(s).find()) {
                    throw new BadRequestException(
                            "Please enter information in English only. " +
                            "Marathi/Hindi or other regional languages are not allowed.");
                }
            }
        }
    }
}
