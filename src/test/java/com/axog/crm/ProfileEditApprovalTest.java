package com.axog.crm;

import com.axog.crm.dto.request.ProfileEditSubmissionRequest;
import com.axog.crm.dto.response.ProfileEditRequestResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.ProfileEditRequest;
import com.axog.crm.entity.ProfileHistory;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.ProfileEditStatus;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.ProfileEditRequestRepository;
import com.axog.crm.repository.ProfileHistoryRepository;
import com.axog.crm.service.ProfileEditService;
import com.axog.crm.util.AddressSanitizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ProfileEditApprovalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private ProfileEditRequestRepository editRequestRepo;

    @Autowired
    private ProfileHistoryRepository historyRepo;

    @Autowired
    private ProfileEditService profileEditService;

    @Autowired
    private ObjectMapper objectMapper;

    private Contractor contractor;

    @BeforeEach
    public void setup() {
        contractor = new Contractor();
        contractor.setContractorName("Rajesh Sharma");
        contractor.setFirmName("Sharma Constructions");
        contractor.setMobile("9888877771");
        contractor.setAltMobile("9888877772");
        contractor.setEmail("rajesh@sharmaconstructions.com");
        contractor.setHomeAddress("12 Ganesh Nagar, Old Subhedar");
        contractor.setOfficeAddress("Shop 4, Shree Complex, Manewada Road");
        contractor.setArea("Manewada");
        contractor.setLandmark("Near Omkar Temple");
        contractor.setPincode("440024");
        contractor.setDistrict("Nagpur");
        contractor.setState("Maharashtra");
        contractor.setStatus(ContractorStatus.ACTIVE);
        contractor.setPackagePlan(PackagePlan.GOLDEN);
        contractor.setSubscriptionExpiry(LocalDate.now().plusMonths(3));
        contractor.setIsLazy(false);
        contractor.setWarningLevel(0);
        contractor = contractorRepo.save(contractor);
    }

    @Test
    public void testSubmitProfileEditDoesNotModifyLiveContractorAndCreatesPendingRequest() {
        ProfileEditSubmissionRequest req = new ProfileEditSubmissionRequest();
        req.setFirmName("Sharma & Sons Infra Ltd");
        req.setAltMobile("9999900000");
        // Address with redundant trailing pincode & district to test backend sanitization
        req.setOfficeAddress("Shop 4 & 5, Shree Complex, Manewada Road, Nagpur, 440024");
        req.setGstNumber("27AABCS1429B1Z");

        ProfileEditRequestResponse res = profileEditService.submitEditRequest(contractor.getId(), req);

        assertNotNull(res);
        assertNotNull(res.getId());
        assertEquals(ProfileEditStatus.PENDING, res.getStatus());
        assertEquals("Sharma & Sons Infra Ltd", res.getNewData().get("firmName"));

        // Verify AddressSanitizer cleaned the redundant trailing district & pincode from officeAddress
        String sanitizedOffice = (String) res.getNewData().get("officeAddress");
        assertFalse(sanitizedOffice.endsWith("440024"), "Trailing pincode should be stripped");
        assertFalse(sanitizedOffice.toLowerCase().endsWith("nagpur"), "Trailing district should be stripped");

        // Verify live profile in DB was NOT modified!
        Contractor live = contractorRepo.findById(contractor.getId()).orElseThrow(AssertionError::new);
        assertEquals("Sharma Constructions", live.getFirmName(), "Live profile must remain unchanged");
        assertEquals("9888877772", live.getAltMobile(), "Live profile must remain unchanged");
        assertEquals("Shop 4, Shree Complex, Manewada Road", live.getOfficeAddress(), "Live profile must remain unchanged");

        // Verify captured old_data in the edit request
        assertEquals("Sharma Constructions", res.getOldData().get("firmName"));
        assertEquals("9888877772", res.getOldData().get("altMobile"));
        assertEquals("Shop 4, Shree Complex, Manewada Road", res.getOldData().get("officeAddress"));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminListRequestsWithOldAndNewData() throws Exception {
        ProfileEditSubmissionRequest req = new ProfileEditSubmissionRequest();
        req.setFirmName("Sharma Prime Infra");
        req.setAltMobile("9111122222");
        profileEditService.submitEditRequest(contractor.getId(), req);

        mockMvc.perform(get("/api/admin/profile-edits")
                        .param("status", "PENDING")
                        .param("contractorId", contractor.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.data.content[0].contractorName").value("Rajesh Sharma"))
                .andExpect(jsonPath("$.data.content[0].oldData.firmName").value("Sharma Constructions"))
                .andExpect(jsonPath("$.data.content[0].newData.firmName").value("Sharma Prime Infra"))
                .andExpect(jsonPath("$.data.content[0].oldData.altMobile").value("9888877772"))
                .andExpect(jsonPath("$.data.content[0].newData.altMobile").value("9111122222"));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminApproveAppliesNewDataAndSavesProfileHistory() throws Exception {
        ProfileEditSubmissionRequest req = new ProfileEditSubmissionRequest();
        req.setFirmName("Sharma World Enterprises");
        req.setAltMobile("9444455555");
        req.setOfficeAddress("Plot 99, Trimurti Nagar");
        req.setGstNumber("27ABCDE1234F1Z5");
        ProfileEditRequestResponse submitted = profileEditService.submitEditRequest(contractor.getId(), req);

        // Pre-condition: history should be empty for this contractor
        List<ProfileHistory> initialHistory = historyRepo.findByContractorIdOrderByCreatedAtDesc(contractor.getId());
        int initialHistoryCount = initialHistory.size();

        // Admin approves the request
        mockMvc.perform(put("/api/admin/profile-edits/" + submitted.getId() + "/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.reviewedBy").value("superadmin"))
                .andExpect(jsonPath("$.data.reviewedAt").isNotEmpty());

        // 1. Verify ProfileEditRequest state in DB
        ProfileEditRequest updatedReq = editRequestRepo.findById(submitted.getId()).orElseThrow(AssertionError::new);
        assertEquals(ProfileEditStatus.APPROVED, updatedReq.getStatus());
        assertEquals("superadmin", updatedReq.getReviewedBy());
        assertNotNull(updatedReq.getReviewedAt());

        // 2. Verify live Contractor entity updated in DB
        Contractor live = contractorRepo.findById(contractor.getId()).orElseThrow(AssertionError::new);
        assertEquals("Sharma World Enterprises", live.getFirmName(), "Live profile must be updated on approval");
        assertEquals("9444455555", live.getAltMobile(), "Live profile must be updated on approval");
        assertEquals("Plot 99, Trimurti Nagar", live.getOfficeAddress(), "Live profile must be updated on approval");
        assertEquals("27ABCDE1234F1Z5", live.getGstNumber(), "Live profile must be updated on approval");

        // 3. Verify ProfileHistory saved with old snapshot
        List<ProfileHistory> historyList = historyRepo.findByContractorIdOrderByCreatedAtDesc(contractor.getId());
        assertEquals(initialHistoryCount + 1, historyList.size(), "Snapshot must be saved to profile_history");

        ProfileHistory history = historyList.get(0);
        assertEquals(submitted.getId(), history.getProfileEditRequestId());
        assertEquals("superadmin", history.getChangedBy());
        assertNotNull(history.getCreatedAt());

        @SuppressWarnings("unchecked")
        Map<String, Object> snapshot = objectMapper.readValue(history.getProfileSnapshot(), Map.class);
        assertNotNull(snapshot);
        assertEquals("Sharma Constructions", snapshot.get("firmName"), "Snapshot must record the old firmName");
        assertEquals("9888877772", snapshot.get("altMobile"), "Snapshot must record the old altMobile");
        assertEquals("Shop 4, Shree Complex, Manewada Road", snapshot.get("officeAddress"), "Snapshot must record the old officeAddress");
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminRejectDoesNotModifyContractorAndRecordsRejectionReason() throws Exception {
        ProfileEditSubmissionRequest req = new ProfileEditSubmissionRequest();
        req.setFirmName("Unapproved Fraud Builders");
        ProfileEditRequestResponse submitted = profileEditService.submitEditRequest(contractor.getId(), req);

        // Admin rejects the request
        mockMvc.perform(put("/api/admin/profile-edits/" + submitted.getId() + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"Firm registration documents missing or invalid\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.reviewedBy").value("superadmin"))
                .andExpect(jsonPath("$.data.rejectionReason").value("Firm registration documents missing or invalid"));

        // 1. Verify ProfileEditRequest state in DB
        ProfileEditRequest updatedReq = editRequestRepo.findById(submitted.getId()).orElseThrow(AssertionError::new);
        assertEquals(ProfileEditStatus.REJECTED, updatedReq.getStatus());
        assertEquals("Firm registration documents missing or invalid", updatedReq.getRejectionReason());
        assertEquals("superadmin", updatedReq.getReviewedBy());

        // 2. Verify live Contractor entity in DB is untouched
        Contractor live = contractorRepo.findById(contractor.getId()).orElseThrow(AssertionError::new);
        assertEquals("Sharma Constructions", live.getFirmName(), "Live profile must remain untouched on rejection");

        // 3. Verify NO history record created on rejection
        List<ProfileHistory> historyList = historyRepo.findByContractorIdOrderByCreatedAtDesc(contractor.getId());
        assertTrue(historyList.isEmpty(), "No history entry should be created on rejection");
    }

    @Test
    public void testAddressSanitizerLogic() {
        // 1. Redundant trailing pin code
        String raw1 = "Plot 42, Gayatri Nagar, Nagpur, 440022";
        String cleaned1 = AddressSanitizer.sanitizeStreetAddress(raw1, "Nagpur", "Maharashtra", "440022");
        assertEquals("Plot 42, Gayatri Nagar", cleaned1);

        // 2. Redundant trailing country "India"
        String raw2 = "Flat 101, Om Palace, Dhantoli, Nagpur, Maharashtra, India";
        String cleaned2 = AddressSanitizer.sanitizeStreetAddress(raw2, "Nagpur", "Maharashtra", "440012");
        assertEquals("Flat 101, Om Palace, Dhantoli", cleaned2);

        // 3. OpenStreetMap administrative district suffixes cleaned
        assertEquals("Nagpur", AddressSanitizer.cleanDistrictName("Nagpur Urban"));
        assertEquals("Nagpur", AddressSanitizer.cleanDistrictName("Nagpur Rural"));
        assertEquals("Wardha", AddressSanitizer.cleanDistrictName("Wardha Tahsil"));
        assertEquals("Amravati", AddressSanitizer.cleanDistrictName("Amravati Division"));
        assertEquals("Pune", AddressSanitizer.cleanDistrictName("Pune District"));
        assertEquals("Haveli", AddressSanitizer.cleanDistrictName("Haveli Taluka"));

        // 4. Full address format without duplicated pincode or district
        String full = AddressSanitizer.formatFullAddress("Plot 42, Gayatri Nagar", "Near IT Park", "Gayatri Nagar", "Nagpur", "Maharashtra", "440022");
        assertNotNull(full);
        assertTrue(full.contains("Plot 42, Gayatri Nagar"));
        assertTrue(full.contains("Nagpur"));
        assertTrue(full.contains("440022"));
        // Pincode should only appear once
        int firstIdx = full.indexOf("440022");
        int lastIdx = full.lastIndexOf("440022");
        assertEquals(firstIdx, lastIdx, "Pincode must only appear once in full address");
    }

    @Test
    public void testContractorAppProfileEndpointsReflectPendingStatus() throws Exception {
        // Submit an edit request
        ProfileEditSubmissionRequest editReq = new ProfileEditSubmissionRequest();
        editReq.setFirmName("New Pending Name");
        ProfileEditRequestResponse submitted = profileEditService.submitEditRequest(contractor.getId(), editReq);

        // Test with mock user contractor_<id>
        mockMvc.perform(get("/api/contractor/profile")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("contractor_" + contractor.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.hasPendingEdit").value(true))
                .andExpect(jsonPath("$.data.pendingEdit.id").value(submitted.getId()))
                .andExpect(jsonPath("$.data.pendingEdit.status").value("PENDING"));

        // Test GET /api/contractor/profile/pending-edit
        mockMvc.perform(get("/api/contractor/profile/pending-edit")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("contractor_" + contractor.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(submitted.getId()))
                .andExpect(jsonPath("$.data.status").value("PENDING"));

        // Test submitting edit via POST /api/contractor/profile/update
        mockMvc.perform(post("/api/contractor/profile/update")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("contractor_" + contractor.getId()).roles("CONTRACTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firmName\": \"Updated Via App POST\", \"altMobile\": \"9000011111\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.newData.firmName").value("Updated Via App POST"));
    }
}
