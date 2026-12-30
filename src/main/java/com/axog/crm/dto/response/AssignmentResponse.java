package com.axog.crm.dto.response;

import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;
import com.axog.crm.enums.ContractorStatus;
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
    private Double           distanceKm;      // e.g. 5.2 (rounded to 1 decimal, null if missing/invalid)
    private String           distanceText;    // e.g. "5.2 km away", or null
    private Long             contractorId;
    private String           contractorName;
    private String           contractorDistrict;
    private Boolean          otherDistrict;
    private String           displayName;
    private Boolean          isLazy;
    private Integer          warningLevel;
    private ContractorStatus contractorStatus;
    private String           contractorStatusReason;
    private Boolean          contractorAvailable;
    private Boolean          isNewContractor;
    private AssignmentStatus assignmentStatus;
    private LeadStatus       status;
    private ContractorAction contractorAction;
    private String           contractorNote;
    private Boolean          phoneRevealed;
    private LocalDateTime    assignedAt;
    private LocalDateTime    expiresAt;
    private Boolean          isExpired;
    private Boolean          isViewed;
    private LocalDateTime    openedAt;
    private Boolean          siteFinal;
    private LocalDateTime    acceptedAt;
    private LocalDateTime    seenAt;
    private String           assignedBy;
    private LocalDateTime    createdAt;
    private Boolean          outOfRadius;
    private Double           serviceRadiusKm;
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
        r.assignedAt       = a.getCreatedAt();
        r.expiresAt        = a.getExpiresAt();
        r.isExpired        = (a.getStatus() == AssignmentStatus.EXPIRED
                || ((a.getStatus() == AssignmentStatus.SEND || a.getStatus() == AssignmentStatus.SENT)
                    && a.getExpiresAt() != null && !LocalDateTime.now().isBefore(a.getExpiresAt())));
        r.isViewed         = Boolean.TRUE.equals(a.getIsViewed());
        r.openedAt         = a.getOpenedAt();
        r.siteFinal        = (a.getContractorAction() == ContractorAction.SITE_FINAL);
        r.acceptedAt       = a.getAcceptedAt();
        r.seenAt           = a.getSeenAt();
        r.assignedBy       = a.getAssignedBy();
        r.createdAt        = a.getCreatedAt();
        r.priority         = a.getPriority();

        if (a.getLead() != null) {
            r.leadId           = a.getLead().getId();
            r.customerName     = a.getLead().getCustomerName();
            String cleanDist   = com.axog.crm.util.AddressSanitizer.cleanDistrictName(a.getLead().getDistrict());
            r.district         = cleanDist;
            r.address          = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(a.getLead().getAddress(), cleanDist);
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
            r.contractorId           = a.getContractor().getId();
            r.contractorName         = a.getContractor().getContractorName();
            r.contractorDistrict     = com.axog.crm.util.AddressSanitizer.cleanDistrictName(a.getContractor().getDistrict());
            r.otherDistrict          = (a.getLead() != null && a.getLead().getDistrict() != null && !a.getLead().getDistrict().trim().isEmpty())
                    && !com.axog.crm.util.AddressSanitizer.isSameDistrict(a.getContractor().getDistrict(), a.getLead().getDistrict());
            r.isLazy                 = Boolean.TRUE.equals(a.getContractor().getIsLazy());
            r.warningLevel           = a.getContractor().getWarningLevel();
            r.contractorStatus       = a.getContractor().getEffectiveStatus();
            r.contractorStatusReason = a.getContractor().getInactiveStatusReason();
            r.contractorAvailable    = a.getContractor().isAvailable();
            r.isNewContractor        = a.getContractor().isNewContractor();
            r.displayName            = Boolean.TRUE.equals(a.getContractor().getIsLazy())
                    ? (a.getContractor().getContractorName() != null ? a.getContractor().getContractorName() : "") + " (Lazy Profile)"
                    : a.getContractor().getContractorName();
        }
        
        // Dynamically calculate distance between customer's live site location and contractor's service location
        r.distanceKm = com.axog.crm.util.DistanceCalculator.calculateDistanceKm(a.getLead(), a.getContractor());
        r.distanceText = com.axog.crm.util.DistanceCalculator.formatDistanceText(r.distanceKm);

        return r;
    }
}
