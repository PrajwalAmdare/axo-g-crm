package com.axog.crm.dto.response;

import com.axog.crm.entity.Contractor;
import lombok.Data;

@Data
public class PublicContractorResponse {

    private Long id;
    private String name;
    private String firmName;
    private String district;
    private String pincode;
    private Integer grade;
    private Integer experienceYears;
    private String workCategories;
    private Integer totalFinals;
    private Double distanceKm;
    private String packageTier; // "Verified" / "Premium" / "Standard"
    private boolean verified; // grade >= 3
    private String gstNumber;
    private String homeAddress;
    private String officeAddress;

    public static PublicContractorResponse from(Contractor c, Double distKm) {
        PublicContractorResponse r = new PublicContractorResponse();
        r.id = c.getId();
        r.name = c.getContractorName();
        r.firmName = c.getFirmName();
        String cleanDist = com.axog.crm.util.AddressSanitizer.cleanDistrictName(c.getDistrict());
        r.district = cleanDist;
        r.pincode = c.getPincode();
        r.grade = c.getGrade();
        r.experienceYears = c.getExperienceYears();
        r.workCategories = c.getWorkCategories();
        r.totalFinals = c.getTotalFinals();
        r.distanceKm = distKm;
        r.verified = c.getGrade() != null && c.getGrade() >= 3;
        r.gstNumber = c.getGstNumber();
        r.homeAddress = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getHomeAddress(), cleanDist);
        r.officeAddress = com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(c.getOfficeAddress(), cleanDist);

        // tier label shown on website
        if (c.getGrade() != null && c.getGrade() >= 4)
            r.packageTier = "AXO-G Verified Premium";
        else if (c.getGrade() != null && c.getGrade() >= 2)
            r.packageTier = "AXO-G Verified";
        else
            r.packageTier = "Listed";
        return r;
    }
}
