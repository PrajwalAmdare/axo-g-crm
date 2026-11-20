package com.axog.crm;

import com.axog.crm.dto.request.ContractorCreateRequest;
import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.PublicInquiryRequest;
import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;           
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.ContractorService;
import com.axog.crm.service.LeadService;
import com.axog.crm.service.OtpService;
import com.axog.crm.service.PublicApiService;
import com.axog.crm.util.AddressSanitizer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class PuneDistrictNormalizationTest {

    @Autowired
    private LeadService leadService;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private ContractorService contractorService;

    @Autowired
    private ContractorRepository contractorRepository;

    @Autowired
    private PublicApiService publicApiService;

    @Autowired
    private OtpService otpService;

    // ─────────────────────────────────────────────────────────────────────────
    // Unit tests: AddressSanitizer.cleanDistrictName
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("AddressSanitizer: Should normalize Pune District variants to 'Pune'")
    public void testCleanDistrictNamePuneVariants() {
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("Pune District"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("pune district"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("PUNE DISTRICT"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("District Pune"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("Pune (District)"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("pune"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("Pune"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("  Pune District  "));
    }

    @Test
    @DisplayName("AddressSanitizer: Should normalize other districts with administrative suffixes/prefixes")
    public void testCleanDistrictNameOtherDistricts() {
        assertEquals("Nagpur", AddressSanitizer.cleanDistrictName("Nagpur District"));
        assertEquals("Nagpur", AddressSanitizer.cleanDistrictName("District Nagpur"));
        assertEquals("Nagpur", AddressSanitizer.cleanDistrictName("Nagpur Division"));
        assertEquals("Nagpur", AddressSanitizer.cleanDistrictName("Nagpur Urban"));
        assertEquals("Thane", AddressSanitizer.cleanDistrictName("Thane District"));
        assertEquals("Thane", AddressSanitizer.cleanDistrictName("District Thane"));
        assertEquals("Nashik", AddressSanitizer.cleanDistrictName("Nashik Rural"));
        assertNull(AddressSanitizer.cleanDistrictName(null));
        assertEquals("", AddressSanitizer.cleanDistrictName(""));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Unit tests: AddressSanitizer.normalizeDistrictsList
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("AddressSanitizer: Should normalize comma-separated districts and remove Pune duplicates")
    public void testNormalizeDistrictsList() {
        assertEquals("Pune,Nagpur", AddressSanitizer.normalizeDistrictsList("Pune District, Nagpur"));
        assertEquals("Pune", AddressSanitizer.normalizeDistrictsList("Pune, Pune District"));
        assertEquals("Pune", AddressSanitizer.normalizeDistrictsList("Pune District, Pune"));
        assertEquals("Pune,Nagpur", AddressSanitizer.normalizeDistrictsList("Pune District, Nagpur District"));
        assertEquals("Pune", AddressSanitizer.normalizeDistrictsList("pune district, PUNE"));
        assertNull(AddressSanitizer.normalizeDistrictsList(null));
        assertEquals("", AddressSanitizer.normalizeDistrictsList(""));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Unit tests: AddressSanitizer.deduplicateCityDistrict
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("AddressSanitizer: Should deduplicate city and district tokens in address strings")
    public void testDeduplicateCityDistrict() {
        assertEquals("Pune", AddressSanitizer.deduplicateCityDistrict("Pune, Pune District", "Pune District"));
        assertEquals("Pune", AddressSanitizer.deduplicateCityDistrict("Pune, Pune", "Pune"));
        assertEquals("Pune", AddressSanitizer.deduplicateCityDistrict("Pune District, Pune", "Pune"));
        assertEquals("Pune", AddressSanitizer.deduplicateCityDistrict("Pune District", "Pune District"));
        assertEquals("Kothrud, Pune", AddressSanitizer.deduplicateCityDistrict("Kothrud, Pune, Pune District", "Pune District"));
        assertEquals("Civil Lines, Nagpur", AddressSanitizer.deduplicateCityDistrict("Civil Lines, Nagpur, Nagpur District", "Nagpur District"));
        assertEquals("FC Road, Pune, Maharashtra 411004",
                AddressSanitizer.deduplicateCityDistrict("FC Road, Pune, Pune District, Maharashtra 411004", "Pune"));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Service test: LeadService.createLead and updateLead
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @WithMockUser(username = "admin_user", roles = {"SUPER_ADMIN"})
    @DisplayName("LeadService: Normalizes Pune District on createLead and updateLead without duplicate city/district")
    public void testLeadServicePuneDistrictNormalization() {
        LeadCreateRequest createReq = new LeadCreateRequest();
        createReq.setCustomerName("Rohan Deshmukh");
        createReq.setMobile("9888877771");
        createReq.setDistrict("Pune District");
        createReq.setAddress("Pune, Pune District");
        createReq.setArea("Kothrud, Pune District");
        createReq.setPincode("411038");
        createReq.setState("Maharashtra");
        createReq.setConstructionWork("Civil Construction");
        createReq.setBudget("50 Lakhs");
        createReq.setStatus(LeadStatus.HOT);
        createReq.setSource("ADMIN_PANEL");

        LeadResponse created = leadService.createLead(createReq);
        assertNotNull(created.getId());
        assertEquals("Pune", created.getDistrict(), "District should be normalized to 'Pune'");
        assertEquals("Pune", created.getAddress(), "Address 'Pune, Pune District' should be deduplicated to 'Pune'");
        assertEquals("Kothrud, Pune", created.getArea(), "Area should be deduplicated to 'Kothrud, Pune'");

        // Verify database persistence
        Lead inDb = leadRepository.findById(created.getId()).orElse(null);
        assertNotNull(inDb);
        assertEquals("Pune", inDb.getDistrict());
        assertEquals("Pune", inDb.getAddress());
        assertEquals("Kothrud, Pune", inDb.getArea());

        // Test update
        LeadCreateRequest updateReq = new LeadCreateRequest();
        updateReq.setDistrict("Pune District");
        updateReq.setAddress("Baner, Pune, Pune District");
        updateReq.setArea("Baner, Pune");

        LeadResponse updated = leadService.updateLead(created.getId(), updateReq);
        assertEquals("Pune", updated.getDistrict());
        assertEquals("Baner, Pune", updated.getAddress(), "Updated address should not duplicate Pune");
        assertEquals("Baner, Pune", updated.getArea());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Service test: ContractorService.create and cleanAndLimitDistricts
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @WithMockUser(username = "admin_user", roles = {"SUPER_ADMIN"})
    @DisplayName("ContractorService: Normalizes Pune District and serviceDistricts on contractor create/update")
    public void testContractorServicePuneDistrictNormalization() {
        ContractorCreateRequest req = new ContractorCreateRequest();
        req.setContractorName("Aman Sharma");
        req.setFirmName("Sharma Associates");
        req.setMobile("9777755551");
        req.setAltMobile("9777755552");
        req.setDistrict("Pune District");
        req.setHomeAddress("Pune, Pune District");
        req.setOfficeAddress("Office 101, FC Road, Pune, Pune District");
        req.setArea("Shivajinagar, Pune District");
        req.setServiceDistricts("Pune District, Pune"); // Duplicate Pune District
        req.setPincode("411005");
        req.setState("Maharashtra");
        req.setGrade(3);
        req.setPackagePlan(PackagePlan.GOLDEN);
        req.setPackageAmount(5000);

        ContractorResponse res = contractorService.create(req);
        assertNotNull(res.getId());
        assertEquals("Pune", res.getDistrict(), "Contractor district should be 'Pune'");
        assertEquals("Pune", res.getHomeAddress(), "Home address should be deduplicated to 'Pune'");
        assertEquals("Office 101, FC Road", res.getOfficeAddress(), "Office address should have trailing district stripped");
        assertEquals("Shivajinagar, Pune", res.getArea(), "Area should not have Pune District");
        assertEquals("Pune", res.getServiceDistricts(), "Service districts should deduplicate 'Pune District, Pune' to 'Pune'");

        // Verify database persistence
        Contractor c = contractorRepository.findById(res.getId()).orElse(null);
        assertNotNull(c);
        assertEquals("Pune", c.getDistrict());
        assertEquals("Pune", c.getServiceDistricts());
        assertEquals("Pune", c.getHomeAddress());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Response DTO tests: LeadResponse and AssignmentResponse
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("LeadResponse.from: Sanitizes raw database rows containing Pune District")
    public void testLeadResponseSanitizationFromRawEntity() {
        Lead l = new Lead();
        l.setId(991L);
        l.setCustomerName("Suresh Patil");
        l.setMobile("9822000000");
        l.setDistrict("Pune District");
        l.setAddress("Pune, Pune District");
        l.setArea("Hadapsar, Pune District");
        l.setStatus(LeadStatus.HOT);

        LeadResponse r = LeadResponse.from(l);
        assertEquals("Pune", r.getDistrict());
        assertEquals("Pune", r.getAddress());
        assertEquals("Hadapsar, Pune", r.getArea());
    }

    @Test
    @DisplayName("AssignmentResponse.from: Sanitizes raw lead address and district")
    public void testAssignmentResponseSanitization() {
        Lead l = new Lead();
        l.setId(992L);
        l.setCustomerName("Anita Joshi");
        l.setMobile("9822111111");
        l.setDistrict("Pune District");
        l.setAddress("Pune, Pune");
        l.setStatus(LeadStatus.PENDING);

        Contractor c = new Contractor();
        c.setId(881L);
        c.setContractorName("Ganesh Constructions");
        c.setDistrict("Pune District");

        LeadAssignment a = new LeadAssignment();
        a.setId(771L);
        a.setLead(l);
        a.setContractor(c);
        a.setStatus(AssignmentStatus.ACCEPTED);
        a.setCreatedAt(LocalDateTime.now());

        AssignmentResponse r = AssignmentResponse.from(a, false);
        assertEquals("Pune", r.getDistrict());
        assertEquals("Pune", r.getAddress(), "Address 'Pune, Pune' should be deduplicated to 'Pune'");
    }

    @Test
    @DisplayName("ContractorResponse.from: Sanitizes contractor address and serviceDistricts")
    public void testContractorResponseSanitization() {
        Contractor c = new Contractor();
        c.setId(882L);
        c.setContractorName("Kiran Infra");
        c.setDistrict("Pune District");
        c.setHomeAddress("Pune, Pune District");
        c.setOfficeAddress("Wakad, Pune, Pune");
        c.setArea("Wakad, Pune District");
        c.setServiceDistricts("Pune District, Nagpur District");

        ContractorResponse r = ContractorResponse.from(c);
        assertEquals("Pune", r.getDistrict());
        assertEquals("Pune", r.getHomeAddress());
        assertEquals("Wakad, Pune", r.getOfficeAddress());
        assertEquals("Wakad, Pune", r.getArea());
        assertEquals("Pune,Nagpur", r.getServiceDistricts());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Service test: PublicApiService.submitInquiry
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("PublicApiService: Normalizes Pune District on web inquiry without duplicate city/district in address")
    public void testPublicInquiryNormalization() {
        String testMobile = "9811122233";
        String otp = otpService.generateOtp("inq_" + testMobile);

        PublicInquiryRequest req = new PublicInquiryRequest();
        req.setCustomerName("Vijay Kulkarni");
        req.setMobile(testMobile);
        req.setOtp(otp);
        req.setDistrict("Pune District");
        req.setCity("Pune");
        req.setPincode("411001");
        req.setState("Maharashtra");
        req.setConstructionWork("Interior Design");
        req.setBudget("20 Lakhs");
        req.setMessage("Looking for contractor in Pune");

        Map<String, Object> resp = publicApiService.submitInquiry(req);
        assertNotNull(resp);
        assertTrue((Boolean) resp.get("success"));
        Long leadId = (Long) resp.get("leadId");
        assertNotNull(leadId);

        Lead savedLead = leadRepository.findById(leadId).orElse(null);
        assertNotNull(savedLead);
        assertEquals("Pune", savedLead.getDistrict(), "District should be 'Pune'");
        assertEquals("Pune", savedLead.getAddress(), "Address should be 'Pune', not 'Pune, Pune District' or 'Pune, Pune'");
    }
}
