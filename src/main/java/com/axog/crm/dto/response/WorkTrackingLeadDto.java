package com.axog.crm.dto.response;

import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.util.AddressSanitizer;
import com.axog.crm.util.WorkDateNormalizer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkTrackingLeadDto {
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
    private String workArea;
    private String workDate;
    private LocalDate followUpDate;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LeadResponse toLeadResponse() {
        LeadResponse r = new LeadResponse();
        r.setId(id);
        r.setCustomerName(customerName);
        r.setMobile(mobile);
        r.setAlternativeMobile(alternativeMobile);
        String cleanDist = AddressSanitizer.cleanDistrictName(district);
        r.setDistrict(cleanDist);
        r.setAddress(AddressSanitizer.deduplicateCityDistrict(address, cleanDist));
        r.setPincode(pincode);
        r.setState(state);
        r.setConstructionWork(constructionWork);
        r.setBudget(budget);
        r.setStatus(status);
        r.setAssignmentStatus(assignmentStatus);
        r.setWorkArea(workArea);
        r.setWorkDate(WorkDateNormalizer.normalizeLenient(workDate));
        r.setFollowUpDate(followUpDate);
        r.setNote(note);
        r.setCreatedAt(createdAt);
        r.setUpdatedAt(updatedAt);
        return r;
    }
}
