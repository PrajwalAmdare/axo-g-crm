package com.axog.crm.dto.response;

import com.axog.crm.entity.Lead;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;
import com.axog.crm.enums.ContractorStatus;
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
    private AssignmentStatus assignmentStatus;
    private ContractorAction lastContractorAction;
    private String lastContractorNote;
    private String workArea;
    private String workDate;
    private String statusLabel;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate followUpDate;
    private String note;
    private String source;
    private String area;
    private Long assignedEmployeeId;
    private String assignedEmployeeName;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private java.math.BigDecimal latitude;
    private java.math.BigDecimal longitude;
    private Long totalContractorsSent;
    private String lastContractorName;
    private ContractorStatus lastContractorStatus;
    private String lastContractorStatusReason;
    private Boolean lastContractorIsNew;
    private String lastContractorDistrict;
    private Boolean lastContractorOtherDistrict;
    private LocalDateTime lastSentAt;
    private String finalizedContractorName;
    private ContractorStatus finalizedContractorStatus;
    private String finalizedContractorStatusReason;
    private Boolean finalizedContractorIsNew;
    private String finalizedContractorDistrict;
    private Boolean finalizedContractorOtherDistrict;
    private Long assignmentId;
    private Double distanceKm;
    private String distanceText;

    public static LeadResponse from(Lead l) {
        LeadResponse r = new LeadResponse();
        r.id                  = l.getId();
        r.customerName        = l.getCustomerName();
        r.mobile              = l.getMobile();
        r.alternativeMobile   = l.getAlternativeMobile();
        String cleanDist      = com.axog.crm.util.AddressSanitizer.cleanDistrictName(l.getDistrict());
        r.district            = cleanDist;
        r.address             = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(l.getAddress(), cleanDist);
        r.pincode             = l.getPincode();
        r.state               = l.getState();
        r.constructionWork    = l.getConstructionWork();
        r.budget              = l.getBudget();
        r.status              = l.getStatus();
        r.assignmentStatus    = l.getAssignmentStatus();
        r.lastContractorAction = l.getLastContractorAction();
        r.lastContractorNote   = l.getLastContractorNote();
        r.workArea            = l.getWorkArea();
        r.workDate            = com.axog.crm.util.WorkDateNormalizer.normalizeLenient(l.getWorkDate());
        r.followUpDate        = l.getFollowUpDate();
        r.note                = l.getNote();
        r.source              = l.getSource();
        r.area                = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(l.getArea(), cleanDist);
        r.createdBy           = l.getCreatedBy();
        r.createdAt           = l.getCreatedAt();
        r.updatedAt           = l.getUpdatedAt();
        r.latitude            = l.getLatitude();
        r.longitude           = l.getLongitude();
        if (l.getAssignedEmployee() != null) {
            r.assignedEmployeeId   = l.getAssignedEmployee().getId();
            r.assignedEmployeeName = l.getAssignedEmployee().getName();
        }
        return r;
    }
}
