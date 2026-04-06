package com.axog.crm.dto.response;

import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentResponse {

    private Long             id;
    private Long             leadId;
    private String           customerName;
    private String           mobile;          // masked unless phoneRevealed
    private String           address;
    private String           district;
    private String           pincode;
    private String           constructionWork;
    private String           budget;
    private String           distanceKm;      // "5 km away"
    private Long             contractorId;
    private String           contractorName;
    private AssignmentStatus status;
    private String           contractorAction;
    private String           contractorNote;
    private Boolean          phoneRevealed;
    private LocalDateTime    expiresAt;
    private LocalDateTime    acceptedAt;
    private String           assignedBy;
    private LocalDateTime    createdAt;

    public static AssignmentResponse from(LeadAssignment a, boolean maskPhone) {
        AssignmentResponse r = new AssignmentResponse();
        r.id               = a.getId();
        r.status           = a.getStatus();
        r.contractorAction = a.getContractorAction();
        r.contractorNote   = a.getContractorNote();
        r.phoneRevealed    = a.getPhoneRevealed();
        r.expiresAt        = a.getExpiresAt();
        r.acceptedAt       = a.getAcceptedAt();
        r.assignedBy       = a.getAssignedBy();
        r.createdAt        = a.getCreatedAt();

        if (a.getLead() != null) {
            r.leadId           = a.getLead().getId();
            r.customerName     = a.getLead().getCustomerName();
            r.address          = a.getLead().getAddress();
            r.district         = a.getLead().getDistrict();
            r.pincode          = a.getLead().getPincode();
            r.constructionWork = a.getLead().getConstructionWork();
            r.budget           = a.getLead().getBudget();
            // Phone masking: hide until accepted
            String phone = a.getLead().getMobile();
            r.mobile = (maskPhone && !Boolean.TRUE.equals(a.getPhoneRevealed()))
                    ? (phone != null ? phone.substring(0, 4) + "••••" + phone.substring(8) : null)
                    : phone;
        }
        if (a.getContractor() != null) {
            r.contractorId   = a.getContractor().getId();
            r.contractorName = a.getContractor().getContractorName();
        }
        return r;
    }
}