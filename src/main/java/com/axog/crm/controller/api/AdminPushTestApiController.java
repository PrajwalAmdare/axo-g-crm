package com.axog.crm.controller.api;

import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.FcmToken;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.FcmTokenRepository;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/push")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
public class AdminPushTestApiController {

    @Autowired
    private FcmTokenRepository fcmTokenRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @PostMapping("/test")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testPush(@RequestParam Long contractorId) {
        Map<String, Object> result = new HashMap<>();
        
        Contractor contractor = contractorRepo.findById(contractorId).orElse(null);
        if (contractor == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Contractor not found"));
        }

        if (FirebaseApp.getApps().isEmpty()) {
            result.put("firebase_status", "NOT_INITIALIZED");
            return ResponseEntity.ok(ApiResponse.ok("Firebase is not initialized", result));
        }
        result.put("firebase_status", "INITIALIZED");

        List<FcmToken> tokens = fcmTokenRepo.findByContractorIdAndIsActiveTrue(contractorId);
        result.put("active_tokens_count", tokens.size());

        if (tokens.isEmpty()) {
            result.put("message", "No active tokens found for this contractor.");
            return ResponseEntity.ok(ApiResponse.ok("Test finished", result));
        }

        int successCount = 0;
        int failCount = 0;
        Map<String, String> data = new HashMap<>();
        data.put("type", "TEST_PUSH");
        data.put("title", "AXO-G Test Push");
        data.put("body", "This is a diagnostic push notification from the admin panel.");

        for (FcmToken ft : tokens) {
            try {
                Notification notification = Notification.builder()
                        .setTitle("AXO-G Test Push")
                        .setBody("This is a diagnostic push notification from the admin panel.")
                        .build();

                AndroidNotification androidNotification = AndroidNotification.builder()
                        .setSound("default")
                        .setChannelId("axo_g_notifications")
                        .setColor("#16A34A")
                        .build();

                Message msg = Message.builder()
                        .setToken(ft.getFcmToken())
                        .setNotification(notification)
                        .putAllData(data)
                        .setAndroidConfig(AndroidConfig.builder()
                                .setPriority(AndroidConfig.Priority.HIGH)
                                .setNotification(androidNotification)
                                .build())
                        .setApnsConfig(ApnsConfig.builder()
                                .setAps(Aps.builder().setSound("default").build())
                                .build())
                        .build();

                String response = FirebaseMessaging.getInstance().send(msg);
                successCount++;
                result.put("token_" + ft.getId(), "SUCCESS: " + response);
            } catch (FirebaseMessagingException e) {
                failCount++;
                result.put("token_" + ft.getId(), "FAIL: " + e.getMessagingErrorCode() + " - " + e.getMessage());
            }
        }

        result.put("success_count", successCount);
        result.put("fail_count", failCount);
        
        return ResponseEntity.ok(ApiResponse.ok("Push test completed", result));
    }

    @PostMapping("/test-chat")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testChatPush(
            @RequestParam Long contractorId,
            @RequestParam(required = false, defaultValue = "12345") String leadId,
            @RequestParam(required = false, defaultValue = "67890") String assignmentId,
            @RequestParam(required = false, defaultValue = "John Doe") String customerName,
            @RequestParam(required = false, defaultValue = "Your message text here...") String messageText) {

        Map<String, Object> result = new HashMap<>();

        Contractor contractor = contractorRepo.findById(contractorId).orElse(null);
        if (contractor == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Contractor not found"));
        }

        if (FirebaseApp.getApps().isEmpty()) {
            result.put("firebase_status", "NOT_INITIALIZED");
            return ResponseEntity.ok(ApiResponse.ok("Firebase is not initialized", result));
        }

        List<FcmToken> tokens = fcmTokenRepo.findByContractorIdAndIsActiveTrue(contractorId);
        result.put("active_tokens_count", tokens.size());

        if (tokens.isEmpty()) {
            result.put("message", "No active tokens found for this contractor.");
            return ResponseEntity.ok(ApiResponse.ok("Test finished", result));
        }

        String title = "New Message from Admin";
        String body = messageText;

        Map<String, String> data = new HashMap<>();
        data.put("type", "chat");
        data.put("leadId", leadId);
        data.put("assignmentId", assignmentId);
        data.put("customerName", customerName);
        data.put("title", title);
        data.put("body", body);

        int successCount = 0;
        int failCount = 0;

        for (FcmToken ft : tokens) {
            try {
                Notification notification = Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build();

                AndroidNotification androidNotification = AndroidNotification.builder()
                        .setSound("default")
                        .setChannelId("axo_g_notifications")
                        .setColor("#16A34A")
                        .build();

                Message msg = Message.builder()
                        .setToken(ft.getFcmToken())
                        .setNotification(notification)
                        .putAllData(data)
                        .setAndroidConfig(AndroidConfig.builder()
                                .setPriority(AndroidConfig.Priority.HIGH)
                                .setNotification(androidNotification)
                                .build())
                        .setApnsConfig(ApnsConfig.builder()
                                .setAps(Aps.builder().setSound("default").build())
                                .build())
                        .build();

                String response = FirebaseMessaging.getInstance().send(msg);
                successCount++;
                result.put("token_" + ft.getId(), "SUCCESS: " + response);
            } catch (FirebaseMessagingException e) {
                failCount++;
                result.put("token_" + ft.getId(), "FAIL: " + e.getMessagingErrorCode() + " - " + e.getMessage());
            }
        }

        result.put("success_count", successCount);
        result.put("fail_count", failCount);
        result.put("payload_sent", data);

        return ResponseEntity.ok(ApiResponse.ok("Chat push test completed", result));
    }
}
