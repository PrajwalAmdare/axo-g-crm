package com.axog.crm.service;

import com.axog.crm.entity.Lead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class WhatsAppService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppService.class);

    @Value("${app.whatsapp.api.url}")
    private String apiUrl;

    @Value("${app.whatsapp.api.key:}")
    private String apiKey;

    @Value("${app.whatsapp.company.id:1856}")
    private String defaultCompanyId;

    private final SettingsService settings;
    private final RestTemplate restTemplate = new RestTemplate();

    public WhatsAppService(SettingsService settings) {
        this.settings = settings;
    }

    private boolean isEnabled() {
        return "true".equalsIgnoreCase(settings.getConfig("whatsapp_enabled", "false"));
    }

    private String getApiKey() {
        return settings.getConfig("whatsapp_api_key", apiKey);
    }

    // ── Long-term lead reminder (3–12 month leads) ───────────────────────
    public void sendLongTermReminder(Lead lead) {
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Would send reminder to {} for lead #{}",
                    lead.getMobile(), lead.getId());
            logSimulatedMessage(lead, "long_term_reminder");
            return;
        }

        Map<String, Object> body = buildMessage(
                lead.getMobile(),
                settings.getConfig("whatsapp_tpl_longterm", "long_term_reminder"),
                Arrays.asList(
                        lead.getCustomerName(),
                        lead.getConstructionWork(),
                        "https://axog.in"));
        send(body, lead.getMobile());
    }

    // ── Follow-up reminder (upcoming follow-up date) ─────────────────────
    public void sendFollowUpReminder(Lead lead) {
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Would send follow-up reminder to {} " +
                    "for lead #{}", lead.getMobile(), lead.getId());
            logSimulatedMessage(lead, "follow_up_reminder");
            return;
        }

        Map<String, Object> body = buildMessage(
                lead.getMobile(),
                settings.getConfig("whatsapp_tpl_followup", "follow_up_reminder"),
                Arrays.asList(
                        lead.getCustomerName(),
                        lead.getFollowUpDate() != null
                                ? lead.getFollowUpDate().toString()
                                : "soon",
                        lead.getConstructionWork()));
        send(body, lead.getMobile());
    }

    // ── Contractor subscription expiry reminder ──────────────────────────
    public void sendSubscriptionReminder(String mobile, String name,
            String expiryDate) {
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Sub expiry reminder → {} ({})", name, mobile);
            return;
        }

        Map<String, Object> body = buildMessage(
                mobile,
                settings.getConfig("whatsapp_tpl_sub_expiry", "subscription_expiry"),
                Arrays.asList(name, expiryDate, "https://axog.in/renew"));
        send(body, mobile);
    }

    // ── OTP verification message ─────────────────────────────────────────
    public boolean sendOtp(String mobile, String otp) {
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Simulated OTP verification message → {} (OTP: {})", mobile, otp);
            return false;
        }

        Map<String, Object> body = buildMessage(
                mobile,
                settings.getConfig("whatsapp_tpl_otp", "otp"),
                Collections.singletonList(otp),
                Collections.singletonList(otp));
        return sendWithStatus(body, mobile);
    }

    // ── Profile Approved Notification ────────────────────────────────────
    public void sendProfileApproved(com.axog.crm.entity.Contractor contractor) {
        String mobile = contractor.getAltMobile() != null && !contractor.getAltMobile().isEmpty()
                ? contractor.getAltMobile()
                : contractor.getMobile();

        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Profile Approved Notification → {} ({})", contractor.getContractorName(), mobile);
            return;
        }

        Map<String, Object> body = buildMessage(
                mobile,
                settings.getConfig("whatsapp_tpl_profile_approved", "profile_approved"),
                Arrays.asList(contractor.getContractorName(),
                        "https://play.google.com/store/apps/details?id=com.axog.contractor"));
        send(body, mobile);
    }

    // ── Profile Rejected Notification ────────────────────────────────────
    public void sendProfileRejected(com.axog.crm.entity.Contractor contractor, String reason) {
        String mobile = contractor.getAltMobile() != null && !contractor.getAltMobile().isEmpty()
                ? contractor.getAltMobile()
                : contractor.getMobile();

        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Profile Rejected Notification → {} ({}) Reason: {}",
                    contractor.getContractorName(), mobile, reason);
            return;
        }

        String supportMobile = settings.getConfig("support_mobile", "9325544274");
        String supportEmail = settings.getConfig("support_email", "support@axog.com");
        String detailedReason = reason + ". Please contact AXO-G support at " + supportMobile + " or email "
                + supportEmail + " for assistance.";
        Map<String, Object> body = buildMessage(
                mobile,
                settings.getConfig("whatsapp_tpl_profile_rejected", "profile_rejected"),
                Arrays.asList(contractor.getContractorName(), detailedReason));
        send(body, mobile);
    }

    public void sendLeadAcknowledgement(Lead lead) {
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Lead Welcome → {}", lead.getMobile());
            return;
        }

        Map<String, Object> body = buildMessage(
                lead.getMobile(),
                settings.getConfig("whatsapp_tpl_welcome", "lead_welcome"),
                Arrays.asList(lead.getCustomerName(), lead.getConstructionWork()));
        send(body, lead.getMobile());
    }

    public void sendLeadAssignedNotification(Lead lead, String contractorName, String contractorMobile) {
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Lead Assigned → {} (Contractor: {})", lead.getMobile(), contractorName);
            return;
        }

        Map<String, Object> body = buildMessage(
                lead.getMobile(),
                settings.getConfig("whatsapp_tpl_assigned", "lead_assigned"),
                Arrays.asList(
                        lead.getCustomerName(),
                        contractorName,
                        contractorMobile,
                        lead.getConstructionWork()));
        send(body, lead.getMobile());
    }

    public void sendLeadAssignedToContractorNotification(String contractorMobile, String contractorName, Lead lead) {
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Lead Assigned to Contractor → {} ({})", contractorMobile, contractorName);
            return;
        }

        Map<String, Object> body = buildMessage(
                contractorMobile,
                settings.getConfig("whatsapp_tpl_contractor_assigned", "lead_assigned_to_contractor"),
                Arrays.asList(
                        contractorName,
                        lead.getCustomerName(),
                        lead.getMobile(),
                        lead.getConstructionWork(),
                        lead.getDistrict()));
        send(body, contractorMobile);
    }

    // ── Superadmin Excel download security alert ─────────────────────────
    public boolean sendExcelDownloadSecurityAlert(
            String mobile,
            String superadminName,
            String requesterName,
            String exportType,
            int recordCount,
            String unlockTimeStr) {
        if (mobile == null || mobile.trim().isEmpty()) {
            return false;
        }
        if (!isEnabled()) {
            log.info("[WhatsApp-DEV] Excel Security Alert -> {} ({}) requested {} ({} records), unlocks at {}",
                    superadminName, mobile, exportType, recordCount, unlockTimeStr);
            return false;
        }

        String tpl = settings.getConfig("whatsapp_tpl_excel_alert", "excel_download_alert");
        Map<String, Object> body = buildMessage(
                mobile,
                tpl,
                Arrays.asList(
                        superadminName != null ? superadminName : "Super Admin",
                        requesterName != null ? requesterName : "Admin",
                        exportType != null ? exportType : "EXCEL",
                        String.valueOf(recordCount),
                        unlockTimeStr != null ? unlockTimeStr : "30 mins"));
        return sendWithStatus(body, mobile);
    }

    private String formatPhoneNumber(String phone) {
        if (phone == null)
            return "";
        String digits = phone.replaceAll("\\D", "");
        if (digits.startsWith("0")) {
            digits = digits.substring(1);
        }
        if (digits.length() == 10) {
            digits = "91" + digits;
        }
        return digits;
    }

    // ── Ominiflow API payload builder ──────────────────────────────────────
    private Map<String, Object> buildMessage(String mobile,
            String templateName,
            List<String> params) {
        return buildMessage(mobile, templateName, params, null);
    }

    private Map<String, Object> buildMessage(String mobile,
            String templateName,
            List<String> bodyParams,
            List<String> buttonParams) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("token", getApiKey());

        String companyId = settings.getConfig("whatsapp_company_id",
                (defaultCompanyId != null && !defaultCompanyId.trim().isEmpty()) ? defaultCompanyId : "1856");
        if (companyId != null && !companyId.trim().isEmpty()) {
            try {
                body.put("company_id", Integer.parseInt(companyId.trim()));
            } catch (NumberFormatException ignored) {
            }
        }

        body.put("phone", formatPhoneNumber(mobile));
        body.put("template_name", templateName);
        body.put("template_language", settings.getConfig("whatsapp_tpl_language", "en_US"));

        List<Map<String, Object>> components = new ArrayList<>();

        if (bodyParams != null && !bodyParams.isEmpty()) {
            Map<String, Object> bodyComp = new LinkedHashMap<>();
            bodyComp.put("type", "body");
            List<Map<String, Object>> paramList = new ArrayList<>();
            for (String val : bodyParams) {
                Map<String, Object> pm = new LinkedHashMap<>();
                pm.put("type", "text");
                pm.put("text", val);
                paramList.add(pm);
            }
            bodyComp.put("parameters", paramList);
            components.add(bodyComp);
        }

        if (buttonParams != null && !buttonParams.isEmpty()) {
            for (int i = 0; i < buttonParams.size(); i++) {
                Map<String, Object> buttonComp = new LinkedHashMap<>();
                buttonComp.put("type", "button");
                buttonComp.put("sub_type", "url");
                buttonComp.put("index", String.valueOf(i));
                List<Map<String, Object>> paramList = new ArrayList<>();
                Map<String, Object> pm = new LinkedHashMap<>();
                pm.put("type", "text");
                pm.put("text", buttonParams.get(i));
                paramList.add(pm);
                buttonComp.put("parameters", paramList);
                components.add(buttonComp);
            }
        }

        body.put("components", components);
        return body;
    }

    private void send(Map<String, Object> body, String mobile) {
        sendWithStatus(body, mobile);
    }

    private boolean sendWithStatus(Map<String, Object> body, String mobile) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            String targetUrl = settings.getConfig("whatsapp_api_url", apiUrl);
            ResponseEntity<String> response = restTemplate.postForEntity(targetUrl, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();
                if (responseBody != null && responseBody.contains("\"status\":\"error\"")) {
                    log.error("[WhatsApp] API returned error for {}: {}", mobile, responseBody);
                    return false;
                }
                log.info("[WhatsApp] Message sent to {}: {}", mobile, responseBody);
                return true;
            }
            log.error("[WhatsApp] Failed for {} — {}",
                    mobile, response.getBody());
            return false;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            log.error("[WhatsApp] HTTP {} error sending to {}: {}", e.getStatusCode(), mobile,
                    e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            log.error("[WhatsApp] Error sending to {}: {}", mobile, e.getMessage());
            return false;
        }
    }

    private void logSimulatedMessage(Lead lead, String type) {
        log.info("=========================================");
        log.info("[WhatsApp SIMULATED] Type: {}", type);
        log.info("  To: {}", lead.getMobile());
        log.info("  Name: {}", lead.getCustomerName());
        log.info("  Work: {}", lead.getConstructionWork());
        log.info("  District: {}", lead.getDistrict());
        log.info("  Lead ID: #{}", lead.getId());
        log.info("=========================================");
    }
}
