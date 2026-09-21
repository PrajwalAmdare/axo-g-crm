package com.axog.crm.dto.response;

import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;
import com.axog.crm.enums.LeadStatus;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentResponse {

    private Long             id;
    private Long             leadId;
    private String           customerName;
    private String           mobile;          // masked unless phoneRevealed
    private String           alternativeMobile; // masked unless phoneRevealed
    private String           address;
    private String           district;
    private String           pincode;
    private String           constructionWork;
    private String           budget;
    private String           workArea;
    private String           distanceKm;      // "5 km away"
    private Long             contractorId;
    private String           contractorName;
    private AssignmentStatus assignmentStatus;
    private LeadStatus       status;
    private ContractorAction contractorAction;
    private String           contractorNote;
    private Boolean          phoneRevealed;
    private LocalDateTime    expiresAt;
    private LocalDateTime    acceptedAt;
    private LocalDateTime    seenAt;
    private String           assignedBy;
    private LocalDateTime    createdAt;
    private Integer          priority;
    private Boolean          isInterested;
    private String           interestedMarkedByAdmin;

    private Long             assignmentId;

    public static AssignmentResponse from(LeadAssignment a, boolean maskPhone) {
        AssignmentResponse r = new AssignmentResponse();
        r.id               = a.getId();
        r.assignmentId     = a.getId();
        r.assignmentStatus = a.getStatus();
        r.contractorAction = a.getContractorAction();
        r.contractorNote   = a.getContractorNote();
        r.phoneRevealed    = a.getPhoneRevealed();
        r.expiresAt        = a.getExpiresAt();
        r.acceptedAt       = a.getAcceptedAt();
        r.seenAt           = a.getSeenAt();
        r.assignedBy       = a.getAssignedBy();
        r.createdAt        = a.getCreatedAt();
        r.priority         = a.getPriority();

        if (a.getLead() != null) {
            r.leadId           = a.getLead().getId();
            r.customerName     = a.getLead().getCustomerName();
            r.address          = a.getLead().getAddress();
            r.district         = a.getLead().getDistrict();
            r.pincode          = a.getLead().getPincode();
            r.constructionWork = a.getLead().getConstructionWork();
            r.budget           = a.getLead().getBudget();
            r.workArea         = a.getLead().getWorkArea();
            r.status           = a.getLead().getStatus();
            r.isInterested     = a.getIsInterested() != null && a.getIsInterested();
            r.interestedMarkedByAdmin = a.getInterestedMarkedByAdmin();

            // Phone masking: Reveal only after acceptance
            String phone = a.getLead().getMobile();
            if (maskPhone && !Boolean.TRUE.equals(a.getPhoneRevealed())) {
                if (phone != null && phone.length() >= 10) {
                    // Standard mask: XXXXXX1234
                    r.mobile = "XXXXXX" + phone.substring(phone.length() - 4);
                } else {
                    r.mobile = "XXXXXXXXXX";
                }
            } else {
                r.mobile = phone;
            }
            
            // Alternative Mobile masking
            String altPhone = a.getLead().getAlternativeMobile();
            if (maskPhone && !Boolean.TRUE.equals(a.getPhoneRevealed())) {
                if (altPhone != null && altPhone.length() >= 10) {
                    r.alternativeMobile = "XXXXXX" + altPhone.substring(altPhone.length() - 4);
                } else if (altPhone != null) {
                    r.alternativeMobile = "XXXXXXXXXX";
                }
            } else {
                r.alternativeMobile = altPhone;
            }
        }
        if (a.getContractor() != null) {
            r.contractorId   = a.getContractor().getId();
            r.contractorName = a.getContractor().getContractorName();
        }
        
        // Dynamically calculate distance between Lead and Contractor (no DB field)
        if (a.getLead() != null && a.getContractor() != null) {
            com.axog.crm.entity.Lead lead = a.getLead();
            com.axog.crm.entity.Contractor contractor = a.getContractor();
            
            if (lead.getLatitude() != null && lead.getLongitude() != null &&
                contractor.getLatitude() != null && contractor.getLongitude() != null) {
                double distance = com.axog.crm.service.SmartMatchingEngine.haversineKm(
                    lead.getLatitude().doubleValue(),
                    lead.getLongitude().doubleValue(),
                    contractor.getLatitude().doubleValue(),
                    contractor.getLongitude().doubleValue()
                );
                r.distanceKm = String.format(java.util.Locale.US, "%.1f km away", distance);
            } else {
                r.distanceKm = "—";
            }
        } else {
            r.distanceKm = "—";
        }
        
        return r;
    }
}
