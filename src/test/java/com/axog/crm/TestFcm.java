package com.axog.crm;

import com.axog.crm.entity.FcmToken;
import com.axog.crm.repository.FcmTokenRepository;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// @SpringBootApplication
public class TestFcm {

    // public static void main(String[] args) {
    //     System.exit(SpringApplication.exit(SpringApplication.run(TestFcm.class, args)));
    // }

    @Bean
    public CommandLineRunner runTest(FcmTokenRepository tokenRepo) {
        return args -> {
            System.out.println("====== FCM TESTER RUNNING ======");
            if (FirebaseApp.getApps().isEmpty()) {
                System.out.println("Firebase is NOT initialized.");
            } else {
                System.out.println("Firebase is initialized.");
            }

            List<FcmToken> tokens = tokenRepo.findAllByIsActiveTrue();
            System.out.println("Found " + tokens.size() + " active tokens in the DB.");

            if (!tokens.isEmpty()) {
                System.out.println("Sending test push to all active tokens...");
                Map<String, String> data = new HashMap<>();
                data.put("type", "TEST_PUSH");
                data.put("title", "AXO-G Test Push");
                data.put("body", "This is a diagnostic push notification.");

                for (FcmToken ft : tokens) {
                    try {
                        Message msg = Message.builder()
                                .setToken(ft.getFcmToken())
                                .putAllData(data)
                                .setAndroidConfig(AndroidConfig.builder()
                                        .setPriority(AndroidConfig.Priority.HIGH)
                                        .build())
                                .build();
                        String resp = FirebaseMessaging.getInstance().send(msg);
                        System.out.println("SUCCESS token " + ft.getId() + ": " + resp);
                    } catch (Exception e) {
                        System.out.println("FAIL token " + ft.getId() + ": " + e.getMessage());
                    }
                }
            } else {
                System.out.println("No tokens found. Ensure the Android app calls /api/contractor/fcm-token.");
            }
            System.out.println("=================================");
        };
    }
}
