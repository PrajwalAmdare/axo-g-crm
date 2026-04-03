package com.axog.crm.dto.response;

import com.axog.crm.entity.Lead;
import com.axog.crm.enums.LeadStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeadResponse {

    private Long id;
    private String customerName;
    private String mobile;
    private String alternativeMobile;
    private String address;
    private String pincode;
    private String district;
    private String state;
    private String constructionWork;
    private String budget;
    private LeadStatus status;
    private String statusLabel;
    private LocalDate followUpDate;
    private String note;
    private String source;
    private Long assignedEmployeeId;
    private String assignedEmployeeName;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static LeadResponse from(Lead l) {
        LeadResponse r = new LeadResponse();
        r.id                  = l.getId();
        r.customerName        = l.getCustomerName();
        r.mobile              = l.getMobile();
        r.alternativeMobile   = l.getAlternativeMobile();
        r.address             = l.getAddress();
        r.pincode             = l.getPincode();
        r.district            = l.getDistrict();
        r.state               = l.getState();
        r.constructionWork    = l.getConstructionWork();
        r.budget              = l.getBudget();
        r.status              = l.getStatus();
        r.followUpDate        = l.getFollowUpDate();
        r.note                = l.getNote();
        r.source              = l.getSource();
        r.createdBy           = l.getCreatedBy();
        r.createdAt           = l.getCreatedAt();
        r.updatedAt           = l.getUpdatedAt();
        if (l.getAssignedEmployee() != null) {
            r.assignedEmployeeId   = l.getAssignedEmployee().getId();
            r.assignedEmployeeName = l.getAssignedEmployee().getName();
        }
        return r;
    }
}