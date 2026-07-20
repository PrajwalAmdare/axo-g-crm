package com.axog.crm.dto.request;

import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import lombok.Data;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.*;

@Data
public class LeadCreateRequest {

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @NotBlank(message = "Mobile is required")
    @Size(min = 10, max = 10, message = "Mobile must be 10 digits")
    @Pattern(regexp = "\\d{10}", message = "Mobile must be numeric")
    private String mobile;

    private String alternativeMobile;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Pincode is required")
    @Size(min = 6, max = 6, message = "Pincode must be 6 digits")
    private String pincode;

    @NotBlank(message = "District is required")
    private String district;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Construction work type is required")
    private String constructionWork;

    private String budget;
    private LeadStatus status = LeadStatus.UNASSIGNED;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate followUpDate;
    private String note;
    private String source = "MANUAL";
    private String area;

    private AssignmentStatus assignmentStatus;
    private String workArea;
    private String workDate;

    private java.math.BigDecimal latitude;
    private java.math.BigDecimal longitude;
}