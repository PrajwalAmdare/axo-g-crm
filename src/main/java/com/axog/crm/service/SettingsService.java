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
        initDefault("google_maps_key", "", "API Key for Google Maps and Places");
        initDefault("whatsapp_enabled", "true", "Enable/Disable WhatsApp notifications");
        initDefault("whatsapp_api_url", "https://whatsapp.ominiflow.com/api/wpbox/sendtemplatemessage", "WhatsApp API Endpoint URL");
        initDefault("whatsapp_api_key", "", "API Key/Token for WhatsApp provider");
        initDefault("whatsapp_company_id", "1035", "Company ID for WhatsApp API");
        initDefault("whatsapp_tpl_language", "en_US", "Default language code for templates");
        initDefault("whatsapp_tpl_welcome", "lead_welcome", "Template name for new leads");
        initDefault("whatsapp_tpl_assigned", "lead_assigned", "Template name for contractor assignment");
        initDefault("whatsapp_tpl_contractor_assigned", "lead_assigned_to_contractor", "Template name for assignment to contractor");
        initDefault("whatsapp_tpl_followup", "follow_up_reminder", "Template name for daily follow-ups");
        initDefault("whatsapp_tpl_longterm", "long_term_reminder", "Template name for 3-12 month leads");
        initDefault("whatsapp_tpl_sub_expiry", "subscription_expiry", "Template name for subscription expiry");
        initDefault("whatsapp_tpl_otp", "otp", "Template name for OTP verification");

        initDefault("matching_radius_km", "100", "Maximum distance for contractor matching");
        initDefault("admin_ip_whitelist", "", "Allowed IP addresses for administrative access (comma-separated, leave blank to disable)");

        // Force enable WhatsApp OTP in existing DB configurations on startup
        configRepo.findById("whatsapp_enabled").ifPresent(cfg -> {
            if ("false".equals(cfg.getConfigValue())) {
                cfg.setConfigValue("true");
                configRepo.save(cfg);
            }
        });

        // Force update default OTP template name to "otp" for Ominiflow
        configRepo.findById("whatsapp_tpl_otp").ifPresent(cfg -> {
            if ("axo_otp_template".equals(cfg.getConfigValue())) {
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
            configRepo.findById(key).ifPresent(config -> {
                config.setConfigValue(value);
                configRepo.save(config);
            });
        });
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
