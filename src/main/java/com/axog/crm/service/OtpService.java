package com.axog.crm.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final int DEFAULT_OTP_TTL_SEC = 300; // 5 minutes
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${app.otp.expiry.seconds:300}")
    private int otpTtlSeconds = DEFAULT_OTP_TTL_SEC;

    private final Map<String, OtpData> storage = new ConcurrentHashMap<>();
    private final Map<String, VerifiedOtpData> verifiedStorage = new ConcurrentHashMap<>();

    private static class OtpData {
        final String otp;
        final long expiry;

        OtpData(String otp, long expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }
    }

    private static class VerifiedOtpData {
        final String otp;
        final long expiry;

        VerifiedOtpData(String otp, long expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }
    }

    public int getOtpTtlSeconds() {
        return otpTtlSeconds > 0 ? otpTtlSeconds : DEFAULT_OTP_TTL_SEC;
    }

    private long getTtlMillis() {
        return getOtpTtlSeconds() * 1000L;
    }

    public static String normalizePhone(String phone) {
        if (phone == null) return "";
        phone = phone.trim();
        String prefix = "";
        String raw = phone;
        if (phone.startsWith("reg_")) {
            prefix = "reg_";
            raw = phone.substring(4);
        } else if (phone.startsWith("inq_")) {
            prefix = "inq_";
            raw = phone.substring(4);
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.startsWith("91") && digits.length() == 12) {
            digits = digits.substring(2);
        } else if (digits.startsWith("0") && digits.length() == 11) {
            digits = digits.substring(1);
        }
        return digits.isEmpty() ? "" : (prefix + digits);
    }

    private static Set<String> buildScopedKeys(String mobile) {
        Set<String> keys = new LinkedHashSet<>();
        if (mobile == null) return keys;
        String trimmed = mobile.trim();
        if (trimmed.isEmpty()) return keys;
        keys.add(trimmed);
        String norm = normalizePhone(trimmed);
        if (!norm.isEmpty()) {
            keys.add(norm);
        }
        return keys;
    }

    // Generate and store OTP for mobile (always clears any prior verified cache for this scope)
    public String generateOtp(String mobile) {
        String otp = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        long expiry = System.currentTimeMillis() + getTtlMillis();
        OtpData data = new OtpData(otp, expiry);

        for (String key : buildScopedKeys(mobile)) {
            storage.put(key, data);
            verifiedStorage.remove(key);
        }
        if (mobile != null) {
            log.info("[OTP] Generated OTP for key: {} (normalized: {})", mobile.trim(), normalizePhone(mobile));
        }
        return otp;
    }

    public void storeOtpForAlias(String alias, String otp) {
        if (alias == null || otp == null) return;
        long expiry = System.currentTimeMillis() + getTtlMillis();
        OtpData data = new OtpData(otp.trim(), expiry);
        for (String key : buildScopedKeys(alias)) {
            storage.put(key, data);
            verifiedStorage.remove(key);
        }
    }

    // Verify OTP — returns true and removes OTP on success
    public boolean verifyOtp(String mobile, String otp) {
        if (mobile == null) return false;
        mobile = mobile.trim();
        String norm = normalizePhone(mobile);
        String cleanOtp = otp != null ? otp.trim() : "";

        // Special case for Play Store testing dummy account
        if ((norm.endsWith("9999999999") || mobile.endsWith("9999999999")) && "123456".equals(cleanOtp)) {
            return true;
        }

        // Only allow previously-verified pass-through within two-step registration ("reg_")
        // and only when the submitted OTP matches the verified OTP
        if (norm.startsWith("reg_") && isVerifiedWithOtp(mobile, cleanOtp)) {
            log.info("[OTP] Already verified previously for registration key: {} / {}", mobile, norm);
            return true;
        }

        if (cleanOtp.isEmpty()) return false;

        Set<String> candidateKeys = buildScopedKeys(mobile);
        for (String key : candidateKeys) {
            OtpData data = storage.get(key);
            if (data != null && data.expiry > System.currentTimeMillis() && data.otp.equals(cleanOtp)) {
                for (String k : candidateKeys) {
                    storage.remove(k);
                    if (k.startsWith("reg_")) {
                        markVerified(k, cleanOtp);
                    }
                }
                log.info("[OTP] Verified successfully for key: {} (matched on {})", mobile, key);
                return true;
            }
        }

        log.warn("[OTP] Verification failed for mobile: {}. Active OTP exists: {}", mobile, hasActiveOtp(mobile));
        return false;
    }

    private void markVerified(String key, String otp) {
        if (key != null && !key.isEmpty() && otp != null) {
            verifiedStorage.put(key, new VerifiedOtpData(otp, System.currentTimeMillis() + getTtlMillis()));
        }
    }

    private boolean isVerifiedWithOtp(String mobile, String otp) {
        if (mobile == null || otp == null || otp.isEmpty()) return false;
        for (String k : buildScopedKeys(mobile)) {
            VerifiedOtpData v = verifiedStorage.get(k);
            if (v != null && v.expiry > System.currentTimeMillis() && v.otp.equals(otp)) {
                return true;
            }
        }
        return false;
    }

    public boolean isVerified(String mobile) {
        if (mobile == null) return false;
        for (String k : buildScopedKeys(mobile)) {
            VerifiedOtpData v = verifiedStorage.get(k);
            if (v != null && v.expiry > System.currentTimeMillis()) return true;
        }
        return false;
    }

    public void clearVerified(String mobile) {
        for (String k : buildScopedKeys(mobile)) {
            verifiedStorage.remove(k);
        }
    }

    public void clearOtp(String... keys) {
        if (keys == null) return;
        for (String key : keys) {
            for (String k : buildScopedKeys(key)) {
                storage.remove(k);
                verifiedStorage.remove(k);
            }
        }
    }

    // Check if OTP exists (not expired)
    public boolean hasActiveOtp(String mobile) {
        if (mobile == null) return false;
        for (String k : buildScopedKeys(mobile)) {
            OtpData data = storage.get(k);
            if (data != null && data.expiry > System.currentTimeMillis()) return true;
        }
        return false;
    }
}
