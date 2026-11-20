package com.axog.crm.controller.api;

import com.axog.crm.dto.request.SendOtpRequest;
import com.axog.crm.dto.request.VerifyOtpRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.repository.ContractorRepository;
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

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest req) {
        String rawMobile = req.getMobile() != null ? req.getMobile().trim() : "";
        String cleanMobile = rawMobile.replaceAll("\\D", "");
        if (cleanMobile.startsWith("91") && cleanMobile.length() == 12) {
            cleanMobile = cleanMobile.substring(2);
        } else if (cleanMobile.startsWith("0") && cleanMobile.length() == 11) {
            cleanMobile = cleanMobile.substring(1);
        }

        String rawAltMobile = req.getAltMobile() != null ? req.getAltMobile().trim() : null;
        String cleanAltMobile = rawAltMobile != null ? rawAltMobile.replaceAll("\\D", "") : null;
        if (cleanAltMobile != null && cleanAltMobile.startsWith("91") && cleanAltMobile.length() == 12) {
            cleanAltMobile = cleanAltMobile.substring(2);
        } else if (cleanAltMobile != null && cleanAltMobile.startsWith("0") && cleanAltMobile.length() == 11) {
            cleanAltMobile = cleanAltMobile.substring(1);
        }

        // Duplicate check
        if (contractorRepo.findByMobileOrAltMobile(cleanMobile, cleanMobile).isPresent()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("A contractor with mobile " + cleanMobile + " is already registered. Please login."));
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
        whatsAppService.sendOtp(targetNumber, otp);

        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "OTP sent to " + targetNumber);
        resp.put("expiresIn", 300);

        if (exposeDevOtp) {
            resp.put("devOtp", otp);
        }

        return ResponseEntity.ok(ApiResponse.ok("OTP sent successfully", resp));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        String mobile = req.getMobile() != null ? req.getMobile().trim() : "";
        String otp = req.getOtp() != null ? req.getOtp().trim() : "";

        if (!otpService.verifyOtp("reg_" + mobile, otp)) {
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

        String cleanMobile = mobile != null ? mobile.trim() : "";
        String cleanAltMobile = altMobile != null ? altMobile.trim() : null;
        String cleanOtp = otp != null ? otp.trim() : "";

        // Verify OTP (check cleanMobile and fallback to cleanAltMobile)
        boolean valid = otpService.verifyOtp("reg_" + cleanMobile, cleanOtp);
        if (!valid && cleanAltMobile != null && !cleanAltMobile.isEmpty()) {
            valid = otpService.verifyOtp("reg_" + cleanAltMobile, cleanOtp);
        }

        if (!valid) {
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid or expired OTP"));
        }

        // Check if contractor already exists
        if (contractorRepo.findByMobileOrAltMobile(cleanMobile, cleanMobile).isPresent()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("A contractor with mobile " + cleanMobile + " is already registered. Please login."));
        }

        validateEnglishOnly(contractorName, firmName, homeAddress, officeAddress, landmark, area, workCategories,
                workingPattern, serviceDistricts, district, state);

        Contractor contractor = new Contractor();
        contractor.setMobile(mobile);
        contractor.setAltMobile(altMobile != null ? altMobile : mobile);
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
        contractor.setArea(AddressSanitizer.deduplicateCityDistrict(area != null ? area.trim() : null, cleanDist));
        contractor.setExperienceYears(experienceYears);
        contractor.setGstNumber(gstNumber);
        contractor.setWorkingPattern(workingPattern);
        contractor.setLatitude(latitude);
        contractor.setLongitude(longitude);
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
        otpService.clearVerified("reg_" + mobile);
        otpService.clearVerified(mobile);

        Map<String, Object> data = new HashMap<>();
        data.put("contractorName", contractor.getContractorName());
        data.put("status", contractor.getStatus().name());

        return ResponseEntity.ok(ApiResponse.ok("Registration successful, pending approval", data));
    }

    private String saveFile(MultipartFile file) throws IOException {
        String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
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
