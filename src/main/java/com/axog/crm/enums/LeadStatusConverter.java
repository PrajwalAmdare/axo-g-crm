package com.axog.crm.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.util.Locale;

@Converter(autoApply = true)
public class LeadStatusConverter implements AttributeConverter<LeadStatus, String> {

    private static final Logger log = LoggerFactory.getLogger(LeadStatusConverter.class);

    @Override
    public String convertToDatabaseColumn(LeadStatus attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public LeadStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        String normalized = dbData.trim().toUpperCase(Locale.ENGLISH);
        if (normalized.isEmpty()) {
            return null;
        }

        switch (normalized) {
            case "URGENT":
            case "HOT LEAD":
                return LeadStatus.HOT;
            case "MEDIUM":
            case "WARM LEAD":
                return LeadStatus.WARM;
            case "LONG_TERM":
            case "LONG TERM":
            case "COLD LEAD":
                return LeadStatus.COLD;
            case "NOT INTERESTED":
                return LeadStatus.NOT_INTERESTED;
            case "WORK STARTED":
                return LeadStatus.WORK_STARTED;
            case "SITE FINAL":
                return LeadStatus.SITE_FINAL;
            default:
                try {
                    return LeadStatus.valueOf(normalized);
                } catch (IllegalArgumentException e) {
                    log.warn("Unrecognized lead status '{}' in database; defaulting to PENDING instead of HOT", dbData);
                    return LeadStatus.PENDING;
                }
        }
    }
}
