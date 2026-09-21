package com.axog.crm.enums;

public enum RegistrationStatus {
    PENDING, // just submitted, waiting for admin review
    APPROVED, // admin approved → contractor can login
    REJECTED, // admin rejected with reason
    INCOMPLETE // missing documents
}
