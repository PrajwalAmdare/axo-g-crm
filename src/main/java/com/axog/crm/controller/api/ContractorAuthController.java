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
import com.axog.crm.service.SettingsService;
import com.axog.crm.service.WhatsAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    @Autowired(required = false)
    private SettingsService settingsService;

    private String normalizeDigits(String phone) {
        if (phone == null) return "";
        String digits = phone.trim().replaceAll("\\D", "");
        if (digits.startsWith("91") && digits.length() == 12) {
            digits = digits.substring(2);
        } else if (digits.startsWith("0") && digits.length() == 11) {
            digits = digits.substring(1);
        }
        return digits;
    }

    private Optional<Contractor> findContractorByLoginPhone(String rawMobile, String cleanMobile) {
        if (cleanMobile != null && !cleanMobile.isEmpty()) {
            Optional<Contractor> byAlt = contractorRepo.findByAltMobile(cleanMobile);
            if (byAlt.isPresent()) return byAlt;

            List<Contractor> byMobList = contractorRepo.findAllByMobile(cleanMobile);
            if (byMobList != null && !byMobList.isEmpty()) return Optional.of(byMobList.get(0));
        }
        if (rawMobile != null && !rawMobile.trim().isEmpty() && !rawMobile.trim().equals(cleanMobile)) {
            String trimmed = rawMobile.trim();
            Optional<Contractor> byAltRaw = contractorRepo.findByAltMobile(trimmed);
            if (byAltRaw.isPresent()) return byAltRaw;

            List<Contractor> byMobRaw = contractorRepo.findAllByMobile(trimmed);
            if (byMobRaw != null && !byMobRaw.isEmpty()) return Optional.of(byMobRaw.get(0));
        }
        return Optional.empty();
    }

    private String getCfg(String key, String fallback) {
        return settingsService != null ? settingsService.getConfig(key, fallback) : fallback;
    }

    private ResponseEntity<?> notRegisteredResponse(String detail) {
        String msg = getCfg("msg_contractor_not_registered",
                "Aapki registration ki process puri nahi hui hai, kripya AXO-G team ke sath contact kijiye.");
        return ResponseEntity.status(403)
                .body(ApiResponse.errorWithCode(msg, "NOT_REGISTER", "NOT_REGISTER", detail));
    }

    private ResponseEntity<?> checkAccountLoginAccess(Contractor c) {
        if (c.getStatus() == ContractorStatus.NOT_REGISTERED) {
            return notRegisteredResponse(c.getRejectionReason());
        }

        if (c.getStatus() == ContractorStatus.BLOCKED) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode(
                            "Your account is blocked. Contact AXO-G support.",
                            "ACCOUNT_BLOCKED", "BLOCKED", c.getBlockReason()));
        }

        if (c.getStatus() == ContractorStatus.PENDING_APPROVAL) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode(
                            "Your registration is under review. We will notify you once approved.",
                            "PENDING_APPROVAL", "PENDING_APPROVAL", null));
        }

        if (c.getStatus() == ContractorStatus.DEACTIVATED
                && c.getRegistrationStatus() == RegistrationStatus.REJECTED) {
            String rejReason = c.getRejectionReason() != null ? c.getRejectionReason() : "Contact AXO-G support.";
            String msg = getCfg("msg_contractor_rejected", "Your registration was rejected.");
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode(msg, "PROFILE_REJECTED", "REJECTED", rejReason));
        }

        if (c.getStatus() == ContractorStatus.DEACTIVATED) {
            String detail = c.getRejectionReason() != null ? c.getRejectionReason() : c.getBlockReason();
            String msg = getCfg("msg_contractor_deactive",
                    "Your account is deactivated. Contact AXO-G support for assistance.");
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode(msg, "DEACTIVE", "DEACTIVE", detail));
        }

        // Expired paid packs remain blocked, whereas Unpaid contractors (subscriptionExpiry == null) are allowed to log in (Point #13)
        if (c.isExpired()) {
            String msg = getCfg("msg_contractor_expired",
                    "आपका पैक समाप्त (Expire) हो गया है। ऐप की सेवाओं का लाभ जारी रखने के लिए AXO-G टीम से संपर्क करके अपना पैक रिन्यू करें।");
            return ResponseEntity.status(403)
                    .body(ApiResponse.errorWithCode(msg, "PACKAGE_EXPIRED", "SUBSCRIPTION_EXPIRED", null));
        }

        return null;
    }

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
        String rawMobile = req.getMobile() != null ? req.getMobile().trim() : "";
        String cleanMobile = normalizeDigits(rawMobile);

        ensureDummyContractorExists(cleanMobile.isEmpty() ? rawMobile : cleanMobile);

        Optional<Contractor> cOpt = findContractorByLoginPhone(rawMobile, cleanMobile);
        if (!cOpt.isPresent()) {
            return notRegisteredResponse(null);
        }
        Contractor c = cOpt.get();

        ResponseEntity<?> blockedResp = checkAccountLoginAccess(c);
        if (blockedResp != null) {
            return blockedResp;
        }

        String altMobile = normalizeDigits(c.getAltMobile());
        String primaryMobile = normalizeDigits(c.getMobile());

        // WhatsApp number target: prefer altMobile if available 10-digits, else cleanMobile
        String targetNumber = (altMobile.length() == 10) ? altMobile : cleanMobile;

        // Generate OTP
        String otp = otpService.generateOtp(targetNumber);

        // Store aliases for all contractor number variants so verification succeeds with any format
        otpService.storeOtpForAlias(rawMobile, otp);
        otpService.storeOtpForAlias(cleanMobile, otp);
        if (!primaryMobile.isEmpty()) otpService.storeOtpForAlias(primaryMobile, otp);
        if (c.getMobile() != null) otpService.storeOtpForAlias(c.getMobile(), otp);
        if (!altMobile.isEmpty()) otpService.storeOtpForAlias(altMobile, otp);
        if (c.getAltMobile() != null) otpService.storeOtpForAlias(c.getAltMobile(), otp);

        // Send OTP via WhatsApp
        boolean sent = whatsAppService.sendOtp(targetNumber, otp);
        if (!sent && !exposeDevOtp && !"9999999999".equals(targetNumber)) {
            return ResponseEntity.status(502)
                    .body(ApiResponse.errorWithCode(
                            "Unable to send OTP via WhatsApp right now. Please try again shortly.",
                            "WHATSAPP_SEND_FAILED", "WHATSAPP_SEND_FAILED", null));
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "OTP sent to " + maskMobile(targetNumber));
        int otpTtl = otpService.getOtpTtlSeconds();
        resp.put("expiresIn", otpTtl);
        resp.put("otpTtlSeconds", otpTtl);
        resp.put("whatsappSent", sent);
        if (exposeDevOtp) {
            resp.put("devOtp", otp);
        }

        return ResponseEntity.ok(ApiResponse.ok("OTP sent", resp));
    }

    // POST /api/auth/contractor/verify-otp
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        String rawMobile = req.getMobile() != null ? req.getMobile().trim() : "";
        String cleanMobile = normalizeDigits(rawMobile);

        ensureDummyContractorExists(cleanMobile.isEmpty() ? rawMobile : cleanMobile);

        // Locate contractor by normalized 10-digit mobile or altMobile first
        Optional<Contractor> cOpt = findContractorByLoginPhone(rawMobile, cleanMobile);
        if (!cOpt.isPresent()) {
            return notRegisteredResponse(null);
        }
        Contractor c = cOpt.get();

        ResponseEntity<?> blockedResp = checkAccountLoginAccess(c);
        if (blockedResp != null) {
            return blockedResp;
        }

        // Verify OTP for normalized/raw number or associated mobile/altMobile
        boolean valid = otpService.verifyOtp(cleanMobile, req.getOtp());
        if (!valid && !rawMobile.equals(cleanMobile)) {
            valid = otpService.verifyOtp(rawMobile, req.getOtp());
        }
        if (!valid && c.getMobile() != null) {
            valid = otpService.verifyOtp(c.getMobile(), req.getOtp());
        }
        if (!valid && c.getAltMobile() != null) {
            valid = otpService.verifyOtp(c.getAltMobile(), req.getOtp());
        }

        if (!valid)
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid or expired OTP"));

        // Mark mobile as verified
        if (!Boolean.TRUE.equals(c.getMobileVerified())) {
            c.setMobileVerified(true);
            contractorRepo.save(c);
        }
        otpService.clearVerified(req.getMobile());
        otpService.clearVerified(cleanMobile);
        otpService.clearVerified(c.getMobile());
        otpService.clearVerified(c.getAltMobile());
        otpService.clearVerified("reg_" + cleanMobile);

        // Generate JWT with role CONTRACTOR (90-day expiry)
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
        resp.setPaid(c.isPaid());
        resp.setGrade(c.getEffectiveGradeString());
        resp.setGradeStars(c.getGrade());
        boolean isLazy = Boolean.TRUE.equals(c.getIsLazy()) || c.getStatus() == ContractorStatus.LAZY_PROFILE;
        resp.setIsLazy(isLazy);
        resp.setLazyProfile(isLazy);
        resp.setWarningLevel(c.getWarningLevel());
        resp.setWarningStatus(c.getWarningLevel() != null && c.getWarningLevel() > 0 ? ("Warning " + c.getWarningLevel()) : null);
        resp.setDisplayName(isLazy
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

        ResponseEntity<?> blockedResp = checkAccountLoginAccess(c);
        if (blockedResp != null) {
            return blockedResp;
        }

        // Generate new tokens
        String newToken = jwtProvider.generateToken("contractor_" + c.getId(), "CONTRACTOR", c.getDistrict());
        String newRefreshToken = jwtProvider.generateRefreshToken("contractor_" + c.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", newToken);
        data.put("refreshToken", newRefreshToken);
        data.put("subscriptionActive", c.isSubscriptionActive());
        data.put("isPaid", c.isPaid());

        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", data));
    }

    private String maskMobile(String m) {
        if (m == null || m.length() < 10)
            return m;
        return m.substring(0, 2) + "••••••" + m.substring(8);
    }
}
