package com.axog.crm.service;

import com.axog.crm.entity.SystemConfig;
import com.axog.crm.repository.SystemConfigRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SettingsService implements ApplicationRunner {

    private final SystemConfigRepository configRepo;

    public SettingsService(SystemConfigRepository configRepo) {
        this.configRepo = configRepo;
    }

    @Override
    public void run(ApplicationArguments args) {
        initDefault("app_name", "AXO-G CRM", "Name of the application");
        initDefault("google_maps_key", "AIzaSyAMM26dmdmwAyjC0cBBISce6X40aOIIj-I", "API Key for Google Maps Platform");
        initDefault("google_places_enabled", "true", "Enable Google Places API for Area suggestions");
        initDefault("routes_api_enabled", "true", "Enable Google Routes API for road distance calculation");
        initDefault("routes_radius_km", "15", "Radius in km to filter contractors for Routes API road distance");
        initDefault("routes_max_contractors", "10", "Maximum contractors to compute road distance for per match");
        initDefault("whatsapp_enabled", "true", "Enable/Disable WhatsApp notifications");
        initDefault("whatsapp_api_url", "https://whatsapp.ominiflow.com/api/wpbox/sendtemplatemessage",
                "WhatsApp API Endpoint URL");
        initDefault("whatsapp_api_key", "dgoFQcCCgdvyS4CHjnPZ7N2ThwHGfifF1bJNNKc4224e82ee",
                "API Key/Token for WhatsApp provider");
        initDefault("whatsapp_company_id", "1856", "Company ID for WhatsApp API");
        initDefault("whatsapp_tpl_language", "en_US", "Default language code for templates");
        initDefault("whatsapp_tpl_welcome", "lead_welcome", "Template name for new leads");
        initDefault("whatsapp_tpl_assigned", "lead_assigned", "Template name for contractor assignment");
        initDefault("whatsapp_tpl_contractor_assigned", "lead_assigned_to_contractor",
                "Template name for assignment to contractor");
        initDefault("whatsapp_tpl_followup", "follow_up_reminder", "Template name for daily follow-ups");
        initDefault("whatsapp_tpl_longterm", "long_term_reminder", "Template name for 3-12 month leads");
        initDefault("whatsapp_tpl_sub_expiry", "subscription_expiry", "Template name for subscription expiry");
        initDefault("whatsapp_tpl_otp", "otp", "Template name for OTP verification");

        initDefault("matching_radius_km", "100", "Maximum distance for contractor matching");
        initDefault("enforce_matching_radius", "false",
                "Strictly block assigning leads when contractor distance exceeds matching_radius_km");
        initDefault("admin_ip_whitelist", "",
                "Allowed IP addresses for administrative access (comma-separated, leave blank to disable)");
        initDefault("msg_contractor_not_registered",
                "Aapki registration ki process puri nahi hui hai, kripya AXO-G team ke sath contact kijiye.",
                "App message shown for NOT_REGISTERED contractors");
        initDefault("msg_contractor_rejected",
                "Your registration was rejected. Contact AXO-G support for assistance.",
                "App message shown for REJECTED contractors");
        initDefault("msg_contractor_deactive",
                "Your account has been deactivated. Contact AXO-G support for assistance.",
                "App message shown for DEACTIVE contractors");
        initDefault("msg_contractor_expired",
                "आपका पैक समाप्त (Expire) हो गया है। ऐप की सेवाओं का लाभ जारी रखने के लिए AXO-G टीम से संपर्क करके अपना पैक रिन्यू करें।",
                "App message shown for expired subscriptions");
        initDefault("excel_download_delay_minutes", "30",
                "Mandatory security wait time in minutes (minimum 30) before Excel sheets can download");
        initDefault("excel_alert_whatsapp_mobile", "",
                "Optional comma-separated Superadmin WhatsApp numbers for Excel security reminders (leave blank for active Superadmins)");
        initDefault("whatsapp_tpl_excel_alert", "excel_download_alert",
                "WhatsApp template name for Superadmin Excel download security alert");

        // Force enable WhatsApp in existing DB configurations on startup
        configRepo.findById("google_maps_key").ifPresent(cfg -> {
            if (cfg.getConfigValue() == null || cfg.getConfigValue().trim().isEmpty()) {
                cfg.setConfigValue("AIzaSyAMM26dmdmwAyjC0cBBISce6X40aOIIj-I");
                configRepo.save(cfg);
            }
        });

        configRepo.findById("whatsapp_enabled").ifPresent(cfg -> {
            if ("false".equals(cfg.getConfigValue())) {
                cfg.setConfigValue("true");
                configRepo.save(cfg);
            }
        });

        // Set default token if empty or old token
        configRepo.findById("whatsapp_api_key").ifPresent(cfg -> {
            if (cfg.getConfigValue() == null || cfg.getConfigValue().trim().isEmpty()
                    || "9glN3SNPck1IGx14UZxPQud9UlrkEsoVuLBc499Hea165b8a".equals(cfg.getConfigValue())) {
                cfg.setConfigValue("dgoFQcCCgdvyS4CHjnPZ7N2ThwHGfifF1bJNNKc4224e82ee");
                configRepo.save(cfg);
            }
        });

        // Ensure default company_id 1856 for Ominiflow
        configRepo.findById("whatsapp_company_id").ifPresent(cfg -> {
            if (cfg.getConfigValue() == null || cfg.getConfigValue().trim().isEmpty()
                    || "1035".equals(cfg.getConfigValue())) {
                cfg.setConfigValue("1856");
                configRepo.save(cfg);
            }
        });

        // Force update default OTP template name to "otp" for Ominiflow
        configRepo.findById("whatsapp_tpl_otp").ifPresent(cfg -> {
            if ("axo_otp_template".equals(cfg.getConfigValue()) || "otp_new".equals(cfg.getConfigValue())) {
                cfg.setConfigValue("otp");
                configRepo.save(cfg);
            }
        });
    }

    private void initDefault(String key, String value, String desc) {
        if (!configRepo.existsById(key)) {
            configRepo.save(new SystemConfig(key, value, desc));
        }
    }

    public Map<String, String> getAllConfigs() {
        List<SystemConfig> configs = configRepo.findAll();
        Map<String, String> map = new HashMap<>();
        for (SystemConfig c : configs) {
            map.put(c.getConfigKey(), c.getConfigValue());
        }
        return map;
    }

    public void updateConfigs(Map<String, String> updates) {
        updates.forEach((key, value) -> {
            String safeValue = value;
            if ("excel_download_delay_minutes".equals(key)) {
                safeValue = String.valueOf(parseDelayMinutes(value));
            }
            String finalVal = safeValue;
            configRepo.findById(key).ifPresent(config -> {
                config.setConfigValue(finalVal);
                configRepo.save(config);
            });
        });
    }

    public int getExcelDownloadDelayMinutes() {
        return parseDelayMinutes(getConfig("excel_download_delay_minutes", "30"));
    }

    private int parseDelayMinutes(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return 30;
        }
        try {
            return Math.max(30, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return 30;
        }
    }

    public String getConfig(String key, String defaultValue) {
        return configRepo.findById(key)
                .map(config -> {
                    String val = config.getConfigValue();
                    return (val == null || val.trim().isEmpty()) ? defaultValue : val;
                })
                .orElse(defaultValue);
    }
}
