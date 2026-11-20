package com.axog.crm.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final int OTP_TTL_SEC = 300; // 5 minutes
    private final Map<String, OtpData> storage = new ConcurrentHashMap<>();
    private final Map<String, Long> verifiedStorage = new ConcurrentHashMap<>();

    private static class OtpData {
        String otp;
        long expiry;
        OtpData(String otp, long expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }
    }

    public static String normalizePhone(String phone) {
        if (phone == null) return "";
        phone = phone.trim();
        boolean isReg = phone.startsWith("reg_");
        String raw = isReg ? phone.substring(4) : phone;
        String digits = raw.replaceAll("\\D", "");
        if (digits.startsWith("91") && digits.length() == 12) {
            digits = digits.substring(2);
        } else if (digits.startsWith("0") && digits.length() == 11) {
            digits = digits.substring(1);
        }
        return isReg ? ("reg_" + digits) : digits;
    }

    // Generate and store OTP for mobile
    public String generateOtp(String mobile) {
        if (mobile != null) mobile = mobile.trim();
        String otp = String.format("%06d", new Random().nextInt(999999));
        long expiry = System.currentTimeMillis() + (OTP_TTL_SEC * 1000);
        OtpData data = new OtpData(otp, expiry);

        if (mobile != null) {
            storage.put(mobile, data);
            String norm = normalizePhone(mobile);
            if (!norm.isEmpty()) {
                storage.put(norm, data);
                if (norm.startsWith("reg_")) {
                    storage.put(norm.substring(4), data);
                } else {
                    storage.put("reg_" + norm, data);
                }
            }
            log.info("[OTP] Generated OTP for key: {} (normalized: {})", mobile, norm);
        }
        return otp;
    }

    public void storeOtpForAlias(String alias, String otp) {
        if (alias == null || otp == null) return;
        alias = alias.trim();
        long expiry = System.currentTimeMillis() + (OTP_TTL_SEC * 1000);
        OtpData data = new OtpData(otp.trim(), expiry);
        storage.put(alias, data);
        String norm = normalizePhone(alias);
        if (!norm.isEmpty()) {
            storage.put(norm, data);
            if (norm.startsWith("reg_")) {
                storage.put(norm.substring(4), data);
            } else {
                storage.put("reg_" + norm, data);
            }
        }
    }

    // Verify OTP — returns true and deletes key on success
    public boolean verifyOtp(String mobile, String otp) {
        if (mobile == null) return false;
        mobile = mobile.trim();
        String norm = normalizePhone(mobile);

        // Special case for Play Store testing dummy account
        if ((norm.endsWith("9999999999") || mobile.endsWith("9999999999")) && "123456".equals(otp != null ? otp.trim() : "")) {
            return true;
        }

        // If already verified previously within TTL
        if (isVerified(mobile) || isVerified(norm)) {
            log.info("[OTP] Already verified previously for key: {} / {}", mobile, norm);
            return true;
        }

        if (otp == null) return false;
        otp = otp.trim();

        // Check all candidate keys
        String bareDigits = norm.startsWith("reg_") ? norm.substring(4) : norm;
        String regKey = "reg_" + bareDigits;
        String[] candidateKeys = new String[] { mobile, norm, bareDigits, regKey };

        for (String key : candidateKeys) {
            if (key == null || key.isEmpty()) continue;
            OtpData data = storage.get(key);
            if (data != null && data.expiry > System.currentTimeMillis() && data.otp.equals(otp)) {
                // Success: clean all candidate keys
                for (String k : candidateKeys) {
                    if (k != null && !k.isEmpty()) {
                        storage.remove(k);
                        markVerified(k);
                    }
                }
                log.info("[OTP] Verified successfully for key: {} (matched on {})", mobile, key);
                return true;
            }
        }

        log.warn("[OTP] Verification failed for mobile: {}. Active OTP exists: {}", mobile, hasActiveOtp(mobile));
        return false;
    }

    private void markVerified(String key) {
        if (key != null && !key.isEmpty()) {
            verifiedStorage.put(key, System.currentTimeMillis() + (OTP_TTL_SEC * 1000));
        }
    }

    public boolean isVerified(String mobile) {
        if (mobile == null) return false;
        mobile = mobile.trim();
        String norm = normalizePhone(mobile);
        String bareDigits = norm.startsWith("reg_") ? norm.substring(4) : norm;
        String regKey = "reg_" + bareDigits;

        for (String k : new String[]{ mobile, norm, bareDigits, regKey }) {
            Long exp = verifiedStorage.get(k);
            if (exp != null && exp > System.currentTimeMillis()) return true;
        }
        return false;
    }

    public void clearVerified(String mobile) {
        if (mobile == null) return;
        mobile = mobile.trim();
        String norm = normalizePhone(mobile);
        String bareDigits = norm.startsWith("reg_") ? norm.substring(4) : norm;
        String regKey = "reg_" + bareDigits;

        for (String k : new String[]{ mobile, norm, bareDigits, regKey }) {
            verifiedStorage.remove(k);
        }
    }

    // Check if OTP exists (not expired)
    public boolean hasActiveOtp(String mobile) {
        if (mobile == null) return false;
        mobile = mobile.trim();
        String norm = normalizePhone(mobile);
        String bareDigits = norm.startsWith("reg_") ? norm.substring(4) : norm;
        String regKey = "reg_" + bareDigits;

        for (String k : new String[]{ mobile, norm, bareDigits, regKey }) {
            OtpData data = storage.get(k);
            if (data != null && data.expiry > System.currentTimeMillis()) return true;
        }
        return false;
    }
}
