package com.axog.crm.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileEditSubmissionRequest {

    @JsonAlias({"name"})
    private String contractorName;

    private String firmName;
    private String altMobile;
    private String email;
    private String homeAddress;
    private String officeAddress;
    private String area;
    private String landmark;
    private String workCategories;
    private String gstNumber;
    private String workingPattern;
    private Integer experienceYears;
}
