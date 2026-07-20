package com.axog.crm.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class OtpService {

    private static final int OTP_TTL_SEC = 300; // 5 minutes
    private final Map<String, OtpData> storage = new ConcurrentHashMap<>();

    private static class OtpData {
        String otp;
        long expiry;
        OtpData(String otp, long expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }
    }

    // Generate and store OTP for mobile
    public String generateOtp(String mobile) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        storage.put(mobile, new OtpData(otp, System.currentTimeMillis() + (OTP_TTL_SEC * 1000)));
        System.out.println("=== GENERATED OTP FOR " + mobile + ": " + otp + " ===");
        return otp;
    }

    // Verify OTP — returns true and deletes key on success
    public boolean verifyOtp(String mobile, String otp) {
        // Special case for Play Store testing dummy account
        if (("9999999999".equals(mobile) || "reg_9999999999".equals(mobile)) && "123456".equals(otp)) {
            return true;
        }
        OtpData data = storage.get(mobile);
        if (data != null && data.expiry > System.currentTimeMillis() && data.otp.equals(otp)) {
            storage.remove(mobile);
            return true;
        }
        return false;
    }

    // Check if OTP exists (not expired)
    public boolean hasActiveOtp(String mobile) {
        OtpData data = storage.get(mobile);
        return data != null && data.expiry > System.currentTimeMillis();
    }
}