package com.axog.crm.enums;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class LeadStatusConverter implements AttributeConverter<LeadStatus, String> {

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
        
        switch (dbData) {
            case "URGENT":
                return LeadStatus.HOT;
            case "MEDIUM":
                return LeadStatus.WARM;
            case "LONG_TERM":
                return LeadStatus.COLD;
            default:
                try {
                    return LeadStatus.valueOf(dbData);
                } catch (IllegalArgumentException e) {
                    return LeadStatus.UNASSIGNED;
                }
        }
    }
}
