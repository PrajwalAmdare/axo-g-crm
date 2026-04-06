package com.axog.crm.enums;

public enum AssignmentStatus {
    SENT, // just sent to contractor app
    ACCEPTED, // contractor accepted (phone revealed)
    CALLED, // contractor called customer
    MEETING_FIXED, // meeting scheduled
    VISIT_FIXED, // site visit confirmed
    SITE_FINAL, // work finalised ✅
    NOT_INTERESTED, // contractor not interested
    TOO_FAR, // contractor says too far
    EXPIRED, // 24hr no action → returned to unassigned
    RECALLED // admin recalled before action
}