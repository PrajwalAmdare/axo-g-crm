package com.axog.crm.controller.api;

import com.axog.crm.dto.request.SendOtpRequest;
import com.axog.crm.dto.request.VerifyOtpRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.service.GeocodingService;
import com.axog.crm.service.OtpService;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.util.AddressSanitizer;
import com.axog.crm.service.WhatsAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/contractor/register")
public class ContractorRegistrationController {

    @Value("${app.otp.expose-dev:true}")
    private boolean exposeDevOtp;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Autowired
    private OtpService otpService;

    @Autowired
    private WhatsAppService whatsAppService;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired(required = false)
    private GeocodingService geocodingService;

    private static String normalizeDigits(String raw) {
        if (raw == null) return "";
        String d = raw.trim().replaceAll("\\D", "");
        if (d.startsWith("91") && d.length() == 12) {
            d = d.substring(2);
        } else if (d.startsWith("0") && d.length() == 11) {
            d = d.substring(1);
        }
        return d;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest req) {
        String rawMobile = req.getMobile() != null ? req.getMobile().trim() : "";
        String cleanMobile = normalizeDigits(rawMobile);

        String rawAltMobile = req.getAltMobile() != null ? req.getAltMobile().trim() : null;
        String cleanAltMobile = rawAltMobile != null ? normalizeDigits(rawAltMobile) : null;
        if (cleanAltMobile != null && cleanAltMobile.isEmpty()) cleanAltMobile = null;

        // Duplicate checks for both primary mobile and WhatsApp altMobile (different mobile != altMobile supported)
        if (!cleanMobile.isEmpty() && (!contractorRepo.findAllByMobile(cleanMobile).isEmpty()
                || contractorRepo.findByAltMobile(cleanMobile).isPresent())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("A contractor with mobile " + cleanMobile + " is already registered. Please login."));
        }
        if (cleanAltMobile != null && !cleanAltMobile.equals(cleanMobile)
                && (!contractorRepo.findAllByMobile(cleanAltMobile).isEmpty()
                || contractorRepo.findByAltMobile(cleanAltMobile).isPresent())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("A contractor with WhatsApp number " + cleanAltMobile + " is already registered. Please login."));
        }

        // WhatsApp number target: prefer cleanAltMobile if valid 10 digits, else cleanMobile
        String targetNumber = (cleanAltMobile != null && cleanAltMobile.length() == 10) ? cleanAltMobile : cleanMobile;

        // Generate OTP
        String otp = otpService.generateOtp("reg_" + targetNumber);
        otpService.storeOtpForAlias("reg_" + cleanMobile, otp);
        otpService.storeOtpForAlias("reg_" + rawMobile, otp);
        if (cleanAltMobile != null) otpService.storeOtpForAlias("reg_" + cleanAltMobile, otp);
        if (rawAltMobile != null) otpService.storeOtpForAlias("reg_" + rawAltMobile, otp);

        // Send OTP via WhatsApp
        boolean sent = whatsAppService.sendOtp(targetNumber, otp);
        if (!sent && !exposeDevOtp) {
            return ResponseEntity.status(502)
                    .body(ApiResponse.errorWithCode(
                            "Unable to send OTP via WhatsApp right now. Please try again shortly.",
                            "WHATSAPP_SEND_FAILED", "WHATSAPP_SEND_FAILED", null));
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "OTP sent to " + targetNumber);
        resp.put("expiresIn", otpService.getOtpTtlSeconds());
        resp.put("whatsappSent", sent);

        if (exposeDevOtp) {
            resp.put("devOtp", otp);
        }

        return ResponseEntity.ok(ApiResponse.ok("OTP sent successfully", resp));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        String rawMobile = req.getMobile() != null ? req.getMobile().trim() : "";
        String cleanMobile = normalizeDigits(rawMobile);
        String otp = req.getOtp() != null ? req.getOtp().trim() : "";

        boolean valid = otpService.verifyOtp("reg_" + cleanMobile, otp);
        if (!valid && !rawMobile.equals(cleanMobile)) {
            valid = otpService.verifyOtp("reg_" + rawMobile, otp);
        }
        if (!valid) {
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid or expired OTP"));
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("verified", true);
        resp.put("message", "OTP verified successfully");
        return ResponseEntity.ok(ApiResponse.ok("OTP verified successfully", resp));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registerContractor(
            @RequestParam("mobile") String mobile,
            @RequestParam(value = "altMobile", required = false) String altMobile,
            @RequestParam("otp") String otp,
            @RequestParam("contractorName") String contractorName,
            @RequestParam(value = "firmName", required = false) String firmName,
            @RequestParam("pincode") String pincode,
            @RequestParam("district") String district,
            @RequestParam("state") String state,
            @RequestParam(value = "workCategories", required = false) String workCategories,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "homeAddress", required = false) String homeAddress,
            @RequestParam(value = "officeAddress", required = false) String officeAddress,
            @RequestParam(value = "landmark", required = false) String landmark,
            @RequestParam(value = "area", required = false) String area,
            @RequestParam(value = "experienceYears", required = false) Integer experienceYears,
            @RequestParam(value = "gstNumber", required = false) String gstNumber,
            @RequestParam(value = "workingPattern", required = false) String workingPattern,
            @RequestParam(value = "latitude", required = false) java.math.BigDecimal latitude,
            @RequestParam(value = "longitude", required = false) java.math.BigDecimal longitude,
            @RequestParam(value = "servicePincodes", required = false) String servicePincodes,
            @RequestParam(value = "serviceDistricts", required = false) String serviceDistricts,
            @RequestParam(value = "aadharImage", required = false) MultipartFile aadharImage,
            @RequestParam(value = "aadharBackImage", required = false) MultipartFile aadharBackImage,
            @RequestParam(value = "electricBillImage", required = false) MultipartFile electricBillImage,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage) {

        String rawMobile = mobile != null ? mobile.trim() : "";
        String cleanMobile = normalizeDigits(rawMobile);
        String rawAltMobile = altMobile != null ? altMobile.trim() : null;
        String cleanAltMobile = (rawAltMobile != null && !rawAltMobile.isEmpty()) ? normalizeDigits(rawAltMobile) : null;
        if (cleanAltMobile != null && cleanAltMobile.isEmpty()) cleanAltMobile = null;
        String cleanOtp = otp != null ? otp.trim() : "";

        // Verify OTP (check cleanMobile, rawMobile, and fallback to cleanAltMobile/rawAltMobile when mobile != altMobile)
        boolean valid = otpService.verifyOtp("reg_" + cleanMobile, cleanOtp);
        if (!valid && !rawMobile.equals(cleanMobile)) {
            valid = otpService.verifyOtp("reg_" + rawMobile, cleanOtp);
        }
        if (!valid && cleanAltMobile != null) {
            valid = otpService.verifyOtp("reg_" + cleanAltMobile, cleanOtp);
        }
        if (!valid && rawAltMobile != null && !rawAltMobile.equals(cleanAltMobile)) {
            valid = otpService.verifyOtp("reg_" + rawAltMobile, cleanOtp);
        }

        if (!valid) {
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid or expired OTP"));
        }

        String persistedMobile = !cleanMobile.isEmpty() ? cleanMobile : rawMobile;
        String persistedAltMobile = (cleanAltMobile != null && !cleanAltMobile.isEmpty()) ? cleanAltMobile : persistedMobile;

        // Check if contractor already exists by mobile or altMobile
        if (!contractorRepo.findAllByMobile(persistedMobile).isEmpty()
                || contractorRepo.findByAltMobile(persistedMobile).isPresent()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("A contractor with mobile " + persistedMobile + " is already registered. Please login."));
        }
        if (!persistedAltMobile.equals(persistedMobile)
                && (!contractorRepo.findAllByMobile(persistedAltMobile).isEmpty()
                || contractorRepo.findByAltMobile(persistedAltMobile).isPresent())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("A contractor with WhatsApp number " + persistedAltMobile + " is already registered. Please login."));
        }

        validateEnglishOnly(contractorName, firmName, homeAddress, officeAddress, landmark, area, workCategories,
                workingPattern, serviceDistricts, district, state);

        Contractor contractor = new Contractor();
        contractor.setMobile(persistedMobile);
        contractor.setAltMobile(persistedAltMobile);
        contractor.setContractorName(contractorName);
        contractor.setFirmName(firmName);
        contractor.setPincode(pincode != null ? pincode.trim() : null);
        String cleanDist = AddressSanitizer.cleanDistrictName(district);
        contractor.setDistrict(cleanDist);
        contractor.setState(state != null ? state.trim() : null);
        contractor.setWorkCategories(workCategories);
        contractor.setEmail(email);
        contractor.setHomeAddress(AddressSanitizer.sanitizeStreetAddress(homeAddress, cleanDist, state, pincode));
        contractor.setOfficeAddress(AddressSanitizer.sanitizeStreetAddress(officeAddress, cleanDist, state, pincode));
        contractor.setLandmark(landmark != null ? landmark.trim() : null);
        String cleanedArea = AddressSanitizer.deduplicateCityDistrict(area != null ? area.trim() : null, cleanDist);
        contractor.setArea(cleanedArea);
        contractor.setExperienceYears(experienceYears);
        contractor.setGstNumber(gstNumber);
        contractor.setWorkingPattern(workingPattern);

        // Preserve live area coordinates sent by the app (Point #4); geocode area/district only when coordinates are missing
        java.math.BigDecimal finalLat = latitude;
        java.math.BigDecimal finalLng = longitude;
        if ((finalLat == null || finalLng == null) && geocodingService != null) {
            try {
                String geoQuery = (cleanedArea != null && !cleanedArea.isEmpty() ? cleanedArea + ", " : "")
                        + (cleanDist != null ? cleanDist : "")
                        + (state != null && !state.trim().isEmpty() ? ", " + state.trim() : "")
                        + (pincode != null && !pincode.trim().isEmpty() ? " " + pincode.trim() : "")
                        + ", India";
                double[] coords = geocodingService.geocode(geoQuery);
                if (coords != null) {
                    finalLat = java.math.BigDecimal.valueOf(coords[0]);
                    finalLng = java.math.BigDecimal.valueOf(coords[1]);
                }
            } catch (Exception ignored) {
            }
        }
        contractor.setLatitude(finalLat);
        contractor.setLongitude(finalLng);
        contractor.setServicePincodes(servicePincodes);
        contractor.setServiceDistricts(AddressSanitizer.normalizeDistrictsList(serviceDistricts));
        contractor.setRegistrationStatus(RegistrationStatus.PENDING);
        contractor.setStatus(ContractorStatus.PENDING_APPROVAL);
        contractor.setSelfRegistered(true);
        contractor.setMobileVerified(true);

        try {
            if (aadharImage != null && !aadharImage.isEmpty()) {
                contractor.setAadharImage(saveFile(aadharImage));
            }
            if (aadharBackImage != null && !aadharBackImage.isEmpty()) {
                contractor.setAadharBackImage(saveFile(aadharBackImage));
            }
            if (electricBillImage != null && !electricBillImage.isEmpty()) {
                contractor.setElectricBillImage(saveFile(electricBillImage));
            }
            if (profileImage != null && !profileImage.isEmpty()) {
                contractor.setProfileImage(saveFile(profileImage));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error("Failed to upload files: " + e.getMessage()));
        }

        contractorRepo.save(contractor);
        otpService.clearOtp(
                "reg_" + persistedMobile,
                "reg_" + persistedAltMobile,
                "reg_" + rawMobile,
                rawAltMobile != null ? "reg_" + rawAltMobile : null
        );

        Map<String, Object> data = new HashMap<>();
        data.put("contractorName", contractor.getContractorName());
        data.put("status", contractor.getStatus().name());

        return ResponseEntity.ok(ApiResponse.ok("Registration successful, pending approval", data));
    }

    private String saveFile(MultipartFile file) throws IOException {
        String original = file.getOriginalFilename();
        String leaf = (original != null && !original.trim().isEmpty())
                ? Paths.get(original.trim()).getFileName().toString()
                : "file";
        String safeName = leaf.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        String filename = UUID.randomUUID().toString() + "_" + safeName;
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath);
        return filename;
    }

    private void validateEnglishOnly(String... inputs) {
        if (inputs == null)
            return;
        for (String s : inputs) {
            if (s != null && !s.trim().isEmpty()) {
                if (!s.matches("^[\\x00-\\x7F]*$")) {
                    throw new BadRequestException(
                            "Please enter information in English only. Marathi/Hindi or other languages are not allowed.");
                }
            }
        }
    }
}
