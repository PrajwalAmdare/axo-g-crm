package com.axog.crm.service;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.FcmToken;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.repository.FcmTokenRepository;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PushNotificationService {

    private static final Logger log = LoggerFactory.getLogger(PushNotificationService.class);

    @Autowired
    private FcmTokenRepository fcmTokenRepo;
    
    @Autowired
    private SettingsService settings;

    // ── Send NEW LEAD notification to contractor ───────────────────────────
    public void notifyNewLead(LeadAssignment assignment) {
        Lead lead = assignment.getLead();
        Contractor contractor = assignment.getContractor();

        String title = "New Lead Assigned!";
        String statusStr = lead.getStatus() != null ? lead.getStatus().name() : "HOT";
        String capitalizedStatus = capitalizeStatus(lead.getStatus());
        String district = lead.getDistrict() != null ? lead.getDistrict() : "";
        String body = "You have a new " + capitalizedStatus + " Lead in " + district + ".";

        String workAreaStr = lead.getWorkArea() != null && !lead.getWorkArea().isEmpty()
                ? lead.getWorkArea()
                : (lead.getConstructionWork() != null ? lead.getConstructionWork() : "");

        sendToContractor(contractor.getId(), title, body,
                "type", "NEW_LEAD",
                "leadId", String.valueOf(lead.getId()),
                "assignmentId", String.valueOf(assignment.getId()),
                "status", statusStr,
                "customerName", lead.getCustomerName() != null ? lead.getCustomerName() : "",
                "workArea", workAreaStr);
    }

    private String capitalizeStatus(LeadStatus status) {
        if (status == null) return "Hot";
        String name = status.name();
        String[] words = name.split("_");
        java.util.List<String> capitalizedWords = new java.util.ArrayList<>();
        for (String word : words) {
            if (word.isEmpty()) continue;
            capitalizedWords.add(word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase());
        }
        return String.join(" ", capitalizedWords);
    }

    // ── Send profile approved notification ────────────────────────────────
    public void notifyProfileApproved(Contractor contractor) {
        String title = "Profile Approved!";
        String body = "Your AXO-G contractor profile has been approved. You can now start receiving leads.";

        sendToContractor(contractor.getId(), title, body,
                "type", "PROFILE_APPROVED");
    }

    // ── Send profile rejected notification ────────────────────────────────
    public void notifyProfileRejected(Contractor contractor, String reason) {
        String supportMobile = settings.getConfig("support_mobile", "9325544274");
        String supportEmail = settings.getConfig("support_email", "support@axog.com");
        String title = "Profile Update";
        String body = "Your contractor profile requires attention: " + reason + ". Please contact AXO-G support at " + supportMobile + " or email " + supportEmail + " for assistance.";

        sendToContractor(contractor.getId(), title, body,
                "type", "PROFILE_REJECTED",
                "reason", reason);
    }

    // ── Send subscription expiry warning ──────────────────────────────────
    public void notifySubscriptionExpiring(Contractor contractor,
            int daysLeft) {
        String title = "Subscription Expiring Soon!";
        String body = "Your AXO-G subscription expires in "
                + daysLeft + " day(s). Renew now to keep receiving leads.";

        sendToContractor(contractor.getId(), title, body,
                "TYPE", "SUBSCRIPTION_EXPIRY",
                "DAYS_LEFT", String.valueOf(daysLeft));
    }

    // ── Send lead recall notification ─────────────────────────────────────
    public void notifyLeadRecalled(LeadAssignment assignment) {
        String title = "Lead Recalled";
        String body = "A lead has been recalled by AXO-G team.";

        sendToContractor(assignment.getContractor().getId(),
                title, body,
                "TYPE", "LEAD_RECALLED",
                "ASSIGNMENT_ID", String.valueOf(assignment.getId()));
    }

    // ── Send lead 48h expiry notification (#12) ───────────────────────────
    public void notifyLeadExpired(LeadAssignment assignment) {
        if (assignment == null || assignment.getContractor() == null || assignment.getLead() == null) return;
        Lead lead = assignment.getLead();
        String title = "Lead Expired";
        String customer = lead.getCustomerName() != null ? lead.getCustomerName() : "Customer";
        String district = lead.getDistrict() != null ? lead.getDistrict() : "";
        String body = "Lead for " + customer + (district.isEmpty() ? "" : " (" + district + ")")
                + " was not accepted within 48 hours and has expired.";

        sendToContractor(assignment.getContractor().getId(),
                title, body,
                "type", "LEAD_EXPIRED",
                "leadId", String.valueOf(lead.getId()),
                "assignmentId", String.valueOf(assignment.getId()));
    }

    // ── Register/update FCM token for contractor ──────────────────────────
    @Transactional
    public void registerToken(Contractor contractor, String token,
            String deviceId, String deviceModel) {
        // Deactivate this device or token if it's currently mapped to any other contractor
        fcmTokenRepo.deactivateOtherContractorsTokens(token, deviceId, contractor.getId());

        FcmToken existing = fcmTokenRepo
                .findByContractorIdAndDeviceId(contractor.getId(), deviceId)
                .orElse(null);

        if (existing != null) {
            existing.setFcmToken(token);
            existing.setIsActive(true);
            fcmTokenRepo.save(existing);
        } else {
            FcmToken ft = new FcmToken();
            ft.setContractor(contractor);
            ft.setFcmToken(token);
            ft.setDeviceId(deviceId);
            ft.setDeviceModel(deviceModel);
            ft.setIsActive(true);
            fcmTokenRepo.save(ft);
        }
        log.info("FCM token registered for contractor: {}",
                contractor.getId());
    }

    @Autowired
    private com.axog.crm.repository.LeadAssignmentRepository assignmentRepo;

    // ── Send new chat message notification ────────────────────────────────
    public void notifyNewChatMessage(Lead lead, String messageText) {
        if (lead == null) return;
        List<LeadAssignment> assignments = assignmentRepo.findByLeadIdOrderByCreatedAtDesc(lead.getId());
        if (assignments != null && !assignments.isEmpty()) {
            for (LeadAssignment assignment : assignments) {
                notifyNewChatMessage(assignment, messageText);
            }
        }
    }

    public void notifyNewChatMessage(LeadAssignment assignment, String messageText) {
        if (assignment == null || assignment.getContractor() == null || assignment.getLead() == null) return;
        Lead lead = assignment.getLead();
        Contractor contractor = assignment.getContractor();

        String title = "New Message from Admin";
        String body = messageText != null ? messageText : "";
        String customerName = lead.getCustomerName() != null ? lead.getCustomerName() : "";

        sendToContractor(contractor.getId(), title, body,
                "type", "chat",
                "leadId", String.valueOf(lead.getId()),
                "assignmentId", String.valueOf(assignment.getId()),
                "customerName", customerName);
    }

    // ── Send broadcast / campaign notification ──────────────────────────
    public void sendBroadcast(String title, String message, String targetDistricts) {
        sendBroadcastCampaign(null, title, message,
                ("ALL".equalsIgnoreCase(targetDistricts) || targetDistricts == null || targetDistricts.trim().isEmpty()) ? "ALL" : "DISTRICTS",
                targetDistricts, "ALL");
    }

    public void sendBroadcastCampaign(Long noteId, String title, String message,
                                      String targetScope, String targetDistricts, String audienceType) {
        if (FirebaseApp.getApps().isEmpty()) {
            log.warn("[FCM] Firebase not initialized — skipping broadcast");
            return;
        }

        List<FcmToken> allActiveTokens = fcmTokenRepo.findAllByIsActiveTrue();
        if (allActiveTokens.isEmpty()) {
            return;
        }

        boolean sendToAllDistricts = "ALL".equalsIgnoreCase(targetScope)
                || "ALL".equalsIgnoreCase(targetDistricts)
                || targetDistricts == null || targetDistricts.trim().isEmpty();
        boolean unpaidOnly = "UNPAID".equalsIgnoreCase(audienceType);

        List<String> normalizedTargetDistricts = sendToAllDistricts
                ? java.util.Collections.emptyList()
                : java.util.Arrays.stream(targetDistricts.split("\\s*,\\s*"))
                        .map(com.axog.crm.util.AddressSanitizer::cleanDistrictName)
                        .filter(s -> s != null && !s.isEmpty())
                        .collect(java.util.stream.Collectors.toList());

        java.util.Map<String, String> data = new java.util.HashMap<>();
        data.put("type", "CAMPAIGN");
        data.put("noteId", noteId != null ? String.valueOf(noteId) : "");
        data.put("audienceType", unpaidOnly ? "UNPAID" : "ALL");
        data.put("title", title != null ? title : "");
        data.put("body", message != null ? message : "");

        for (FcmToken ft : allActiveTokens) {
            Contractor c = ft.getContractor();
            if (c == null) {
                continue;
            }
            if (c.getStatus() == com.axog.crm.enums.ContractorStatus.BLOCKED
                    || c.getStatus() == com.axog.crm.enums.ContractorStatus.DEACTIVATED
                    || c.getStatus() == com.axog.crm.enums.ContractorStatus.PENDING_APPROVAL
                    || c.getStatus() == com.axog.crm.enums.ContractorStatus.NOT_REGISTERED) {
                continue;
            }

            if (unpaidOnly && c.isSubscriptionActive()) {
                continue;
            }

            if (!sendToAllDistricts && !normalizedTargetDistricts.isEmpty()) {
                boolean matchesDistrict = com.axog.crm.util.AddressSanitizer.contractorServesAnyDistrict(
                        c.getDistrict(), c.getServiceDistricts(), normalizedTargetDistricts);
                if (!matchesDistrict) {
                    continue;
                }
            }

            try {
                Notification notification = Notification.builder()
                        .setTitle(title != null ? title : "")
                        .setBody(message != null ? message : "")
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

                FirebaseMessaging.getInstance().send(msg);
            } catch (FirebaseMessagingException e) {
                if ("registration-token-not-registered".equals(e.getMessagingErrorCode().name())) {
                    ft.setIsActive(false);
                    fcmTokenRepo.save(ft);
                } else {
                    log.error("[FCM] Broadcast failed for token: {}", e.getMessage());
                }
            }
        }
    }

    // ── Core send method ──────────────────────────────────────────────────
    private void sendToContractor(Long contractorId,
            String title, String body,
            String... dataKV) {
        if (FirebaseApp.getApps().isEmpty()) {
            log.warn("[FCM] Firebase not initialized — skipping push to {}",
                    contractorId);
            return;
        }

        List<FcmToken> tokens = fcmTokenRepo.findByContractorIdAndIsActiveTrue(contractorId);

        if (tokens.isEmpty()) {
            log.debug("[FCM] No active tokens for contractor {}", contractorId);
            return;
        }

        // Build data map
        java.util.Map<String, String> data = new java.util.HashMap<>();
        data.put("title", title != null ? title : "");
        data.put("body", body != null ? body : "");
        for (int i = 0; i < dataKV.length - 1; i += 2) {
            data.put(dataKV[i], dataKV[i + 1]);
        }

        for (FcmToken ft : tokens) {
            try {
                Notification notification = Notification.builder()
                        .setTitle(title != null ? title : "")
                        .setBody(body != null ? body : "")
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

                String response = FirebaseMessaging
                        .getInstance().send(msg);
                log.info("[FCM] Sent to {} → {}", ft.getFcmToken(), response);

            } catch (FirebaseMessagingException e) {
                // Token invalid — deactivate it
                if ("registration-token-not-registered"
                        .equals(e.getMessagingErrorCode().name())) {
                    ft.setIsActive(false);
                    fcmTokenRepo.save(ft);
                    log.warn("[FCM] Token deactivated (not registered): {}",
                            ft.getFcmToken());
                } else {
                    log.error("[FCM] Send failed: {}", e.getMessage());
                }
            }
        }
    }
}
