package com.axog.crm.controller.api;

import com.axog.crm.dto.request.SendOtpRequest;
import com.axog.crm.dto.request.VerifyOtpRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.ContractorAuthResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.security.JwtTokenProvider;
import com.axog.crm.service.OtpService;
import com.axog.crm.service.WhatsAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/contractor")
public class ContractorAuthController {

    @Value("${app.otp.expose-dev:true}")
    private boolean exposeDevOtp;

    @Autowired
    private OtpService otpService;
    @Autowired
    private ContractorRepository contractorRepo;
    @Autowired
    private WhatsAppService whatsAppService;
    @Autowired
    private JwtTokenProvider jwtProvider;

    private void ensureDummyContractorExists(String mobile) {
        if ("9999999999".equals(mobile)) {
            java.util.Optional<Contractor> existingByAlt = contractorRepo.findByAltMobile("9999999999");
            java.util.Optional<Contractor> existingByMobile = contractorRepo.findByMobile("9999999999");
            
            if (existingByAlt.isPresent()) {
                Contractor c = existingByAlt.get();
                boolean changed = false;
                if (!"9999999999".equals(c.getMobile())) {
                    c.setMobile("9999999999");
                    changed = true;
                }
                if (c.getStatus() != ContractorStatus.ACTIVE) {
                    c.setStatus(ContractorStatus.ACTIVE);
                    changed = true;
                }
                if (c.getRegistrationStatus() != RegistrationStatus.APPROVED) {
                    c.setRegistrationStatus(RegistrationStatus.APPROVED);
                    changed = true;
                }
                if (c.getPackagePlan() != PackagePlan.FREE_5YEAR) {
                    c.setPackagePlan(PackagePlan.FREE_5YEAR);
                    changed = true;
                }
                if (changed) {
                    contractorRepo.save(c);
                }
            } else if (existingByMobile.isPresent()) {
                Contractor c = existingByMobile.get();
                c.setAltMobile("9999999999");
                c.setStatus(ContractorStatus.ACTIVE);
                c.setRegistrationStatus(RegistrationStatus.APPROVED);
                c.setPackagePlan(PackagePlan.FREE_5YEAR);
                contractorRepo.save(c);
            } else {
                Contractor c = new Contractor();
                c.setContractorName("Play Store Tester");
                c.setFirmName("AXO-G Tester Firm");
                c.setMobile("9999999999");
                c.setAltMobile("9999999999");
                c.setPincode("440001");
                c.setDistrict("Nagpur");
                c.setState("Maharashtra");
                c.setStatus(ContractorStatus.ACTIVE);
                c.setRegistrationStatus(RegistrationStatus.APPROVED);
                c.setSelfRegistered(true);
                c.setMobileVerified(true);
                c.setPackagePlan(PackagePlan.FREE_5YEAR);

                contractorRepo.save(c);
                System.out.println("=== DUMMY CONTRACTOR FOR PLAY STORE REVIEW CREATED ===");
            }
        }
    }

    // POST /api/auth/contractor/send-otp
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest req) {
        ensureDummyContractorExists(req.getMobile());
        // Verify contractor exists via mobile or WhatsApp (alt) number
        Contractor c = contractorRepo.findByMobileOrAltMobile(req.getMobile(), req.getMobile())
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "mobile/altMobile", req.getMobile()));

        if (c.getStatus() == ContractorStatus.BLOCKED)
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("Your account is blocked. Contact AXO-G support.", "ACCOUNT_BLOCKED", null));

        if (c.getStatus() == ContractorStatus.PENDING_APPROVAL)
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("Your registration is under review. We will notify you once approved.", "PENDING_APPROVAL", null));

        if (c.getStatus() == ContractorStatus.DEACTIVATED
                && c.getRegistrationStatus() == RegistrationStatus.REJECTED) {
            String rejReason = c.getRejectionReason() != null ? c.getRejectionReason() : "Contact AXO-G support.";
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("Your registration was rejected.", "PROFILE_REJECTED", rejReason));
        }

        if (c.getStatus() == ContractorStatus.SUBSCRIPTION_EXPIRED || (c.getStatus() == ContractorStatus.ACTIVE && !c.isSubscriptionActive())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("आपका पैक समाप्त (Expire) हो गया है। ऐप की सेवाओं का लाभ जारी रखने के लिए AXO-G टीम से संपर्क करके अपना पैक रिन्यू करें।", "PACKAGE_EXPIRED", null));
        }

        String rawMobile = req.getMobile() != null ? req.getMobile().trim() : "";
        String cleanMobile = rawMobile.replaceAll("\\D", "");
        if (cleanMobile.startsWith("91") && cleanMobile.length() == 12) {
            cleanMobile = cleanMobile.substring(2);
        } else if (cleanMobile.startsWith("0") && cleanMobile.length() == 11) {
            cleanMobile = cleanMobile.substring(1);
        }

        String altMobile = (c.getAltMobile() != null && !c.getAltMobile().trim().isEmpty()) ? c.getAltMobile().trim() : null;
        String primaryMobile = (c.getMobile() != null && !c.getMobile().trim().isEmpty()) ? c.getMobile().trim() : null;

        // WhatsApp number target: prefer altMobile if available 10-digits, else cleanMobile
        String targetNumber = (altMobile != null && altMobile.matches("^[0-9]{10}$")) ? altMobile : cleanMobile;

        // Generate OTP
        String otp = otpService.generateOtp(targetNumber);

        // Store aliases for all contractor number variants so verification succeeds with any format
        otpService.storeOtpForAlias(rawMobile, otp);
        otpService.storeOtpForAlias(cleanMobile, otp);
        if (primaryMobile != null) otpService.storeOtpForAlias(primaryMobile, otp);
        if (altMobile != null) otpService.storeOtpForAlias(altMobile, otp);

        // Send OTP via WhatsApp (or log in dev)
        whatsAppService.sendOtp(targetNumber, otp);

        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "OTP sent to " + maskMobile(targetNumber));
        resp.put("expiresIn", 300);
        // Expose OTP only in dev mode
        if (exposeDevOtp) {
            resp.put("devOtp", otp);
        }

        return ResponseEntity.ok(ApiResponse.ok("OTP sent", resp));
    }

    // POST /api/auth/contractor/verify-otp
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        ensureDummyContractorExists(req.getMobile());

        // Locate contractor by mobile or WhatsApp altMobile first
        Contractor c = contractorRepo.findByMobileOrAltMobile(req.getMobile(), req.getMobile())
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "mobile/altMobile", req.getMobile()));

        // Verify OTP for the provided number or associated mobile/altMobile
        boolean valid = otpService.verifyOtp(req.getMobile(), req.getOtp());
        if (!valid && c.getMobile() != null) {
            valid = otpService.verifyOtp(c.getMobile(), req.getOtp());
        }
        if (!valid && c.getAltMobile() != null) {
            valid = otpService.verifyOtp(c.getAltMobile(), req.getOtp());
        }

        if (!valid)
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid or expired OTP"));

        // In verifyOtp(), after finding contractor, REPLACE the blocked check:
        if (c.getStatus() == ContractorStatus.BLOCKED)
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("Your account is blocked. Contact AXO-G support.", "ACCOUNT_BLOCKED", null));

        if (c.getStatus() == ContractorStatus.PENDING_APPROVAL)
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("Your registration is under review. We will notify you once approved.", "PENDING_APPROVAL", null));

        if (c.getStatus() == ContractorStatus.DEACTIVATED
                && c.getRegistrationStatus() == RegistrationStatus.REJECTED) {
            String rejReason = c.getRejectionReason() != null ? c.getRejectionReason() : "Contact AXO-G support.";
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("Your registration was rejected.", "PROFILE_REJECTED", rejReason));
        }
        
        if (c.getStatus() == ContractorStatus.SUBSCRIPTION_EXPIRED || (c.getStatus() == ContractorStatus.ACTIVE && !c.isSubscriptionActive())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("आपका पैक समाप्त (Expire) हो गया है। ऐप की सेवाओं का लाभ जारी रखने के लिए AXO-G टीम से संपर्क करके अपना पैक रिन्यू करें।", "PACKAGE_EXPIRED", null));
        }
        // Generate JWT with role CONTRACTOR
        // Mark mobile as verified
        if (!Boolean.TRUE.equals(c.getMobileVerified())) {
            c.setMobileVerified(true);
            contractorRepo.save(c);
        }
        otpService.clearVerified(req.getMobile());
        otpService.clearVerified("reg_" + req.getMobile());

        // Generate JWT with role CONTRACTOR
        String token = jwtProvider.generateToken(
                "contractor_" + c.getId(),
                "CONTRACTOR",
                c.getDistrict());

        String refreshToken = jwtProvider.generateRefreshToken("contractor_" + c.getId());

        ContractorAuthResponse resp = new ContractorAuthResponse();
        resp.setToken(token);
        resp.setRefreshToken(refreshToken);
        resp.setContractorId(c.getId());
        resp.setName(c.getContractorName());
        resp.setFirmName(c.getFirmName());
        resp.setStatus(c.getStatus() == ContractorStatus.LAZY_PROFILE ? ContractorStatus.ACTIVE : c.getStatus());
        resp.setPackagePlan(c.getPackagePlan());
        resp.setSubscriptionExpiry(c.getSubscriptionExpiry());
        resp.setSubscriptionActive(c.isSubscriptionActive());
        resp.setGrade(c.getGrade());
        resp.setIsLazy(Boolean.TRUE.equals(c.getIsLazy()));
        resp.setWarningLevel(c.getWarningLevel());
        resp.setDisplayName(Boolean.TRUE.equals(c.getIsLazy())
                ? (c.getContractorName() != null ? c.getContractorName() : "") + " (Lazy Profile)"
                : c.getContractorName());

        return ResponseEntity.ok(ApiResponse.ok("Login successful", resp));
    }

    // POST /api/auth/contractor/refresh
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || !jwtProvider.validateToken(refreshToken)) {
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid or expired refresh token"));
        }

        String subject = jwtProvider.getUsernameFromToken(refreshToken); // "contractor_ID"
        if (!subject.startsWith("contractor_")) {
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid token type"));
        }
        
        Long cid = Long.parseLong(subject.substring("contractor_".length()));
        
        Contractor c = contractorRepo.findById(cid)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", cid));

        if (c.getStatus() == ContractorStatus.BLOCKED)
            return ResponseEntity.status(403).body(ApiResponse.error("Account blocked"));
            
        if (c.getStatus() == ContractorStatus.SUBSCRIPTION_EXPIRED || (c.getStatus() == ContractorStatus.ACTIVE && !c.isSubscriptionActive())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode("आपका पैक समाप्त (Expire) हो गया है। ऐप की सेवाओं का लाभ जारी रखने के लिए AXO-G टीम से संपर्क करके अपना पैक रिन्यू करें।", "PACKAGE_EXPIRED", null));
        }

        // Generate new tokens
        String newToken = jwtProvider.generateToken("contractor_" + c.getId(), "CONTRACTOR", c.getDistrict());
        String newRefreshToken = jwtProvider.generateRefreshToken("contractor_" + c.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", newToken);
        data.put("refreshToken", newRefreshToken);

        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", data));
    }

    private String maskMobile(String m) {
        if (m == null || m.length() < 10)
            return m;
        return m.substring(0, 2) + "••••••" + m.substring(8);
    }
}
