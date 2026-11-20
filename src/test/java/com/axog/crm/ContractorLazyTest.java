package com.axog.crm;

import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.service.SmartMatchingEngine;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ContractorLazyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private SmartMatchingEngine matchingEngine;

    @Autowired
    private ObjectMapper objectMapper;

    private Contractor activeContractor;

    @BeforeEach
    public void setup() {
        activeContractor = new Contractor();
        activeContractor.setContractorName("Rajesh Construction");
        activeContractor.setFirmName("Rajesh Builders");
        activeContractor.setMobile("9888877771");
        activeContractor.setAltMobile("9888877772");
        activeContractor.setPincode("440001");
        activeContractor.setDistrict("Nagpur");
        activeContractor.setState("Maharashtra");
        activeContractor.setStatus(ContractorStatus.ACTIVE);
        activeContractor.setPackagePlan(PackagePlan.GOLDEN);
        activeContractor.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        activeContractor.setIsLazy(false);
        activeContractor = contractorRepo.save(activeContractor);
    }

    @Test
    public void testEntityAndResponseDisplayNameContract() {
        // 1. Non-lazy contractor
        Contractor c1 = new Contractor();
        c1.setContractorName("Amit Sharma");
        c1.setIsLazy(false);
        ContractorResponse res1 = ContractorResponse.from(c1);

        assertFalse(res1.getIsLazy());
        assertEquals("Amit Sharma", res1.getName());
        assertEquals("Amit Sharma", res1.getContractorName());
        assertEquals("Amit Sharma", res1.getDisplayName());

        // 2. Lazy contractor
        Contractor c2 = new Contractor();
        c2.setContractorName("Sunil Verma");
        c2.setIsLazy(true);
        ContractorResponse res2 = ContractorResponse.from(c2);

        assertTrue(res2.getIsLazy());
        assertEquals("Sunil Verma", res2.getName());
        assertEquals("Sunil Verma", res2.getContractorName());
        assertEquals("Sunil Verma (Lazy Profile)", res2.getDisplayName());
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminApiSetAndUnsetLazy() throws Exception {
        Long id = activeContractor.getId();

        // 1. Set isLazy = true
        mockMvc.perform(put("/api/admin/contractors/" + id + "/lazy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isLazy\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isLazy").value(true))
                .andExpect(jsonPath("$.data.name").value("Rajesh Construction"))
                .andExpect(jsonPath("$.data.displayName").value("Rajesh Construction (Lazy Profile)"));

        Contractor updated = contractorRepo.findById(id).orElseThrow(AssertionError::new);
        assertTrue(updated.getIsLazy());

        // 2. Unset isLazy = false
        mockMvc.perform(put("/api/admin/contractors/" + id + "/lazy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isLazy\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isLazy").value(false))
                .andExpect(jsonPath("$.data.name").value("Rajesh Construction"))
                .andExpect(jsonPath("$.data.displayName").value("Rajesh Construction"));

        updated = contractorRepo.findById(id).orElseThrow(AssertionError::new);
        assertFalse(updated.getIsLazy());
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminApiValidationRequiresIsLazy() throws Exception {
        Long id = activeContractor.getId();

        // Missing isLazy should return 400 Bad Request
        mockMvc.perform(put("/api/admin/contractors/" + id + "/lazy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testCrmContractorListApiIncludesIsLazyAndDisplayName() throws Exception {
        // Set contractor as lazy
        activeContractor.setIsLazy(true);
        contractorRepo.save(activeContractor);

        mockMvc.perform(get("/api/admin/contractors")
                        .param("district", "Nagpur")
                        .param("search", "Rajesh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].isLazy").value(true))
                .andExpect(jsonPath("$.data.content[0].warningLevel").value(0))
                .andExpect(jsonPath("$.data.content[0].name").value("Rajesh Construction"))
                .andExpect(jsonPath("$.data.content[0].displayName").value("Rajesh Construction (Lazy Profile)"));
    }

    @Test
    public void testContractorAppProfileIncludesIsLazy() throws Exception {
        // Authenticate as contractor
        activeContractor.setIsLazy(true);
        contractorRepo.save(activeContractor);

        mockMvc.perform(get("/api/contractor/profile")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("contractor_" + activeContractor.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isLazy").value(true))
                .andExpect(jsonPath("$.data.warningLevel").value(0))
                .andExpect(jsonPath("$.data.name").value("Rajesh Construction"))
                .andExpect(jsonPath("$.data.displayName").value("Rajesh Construction (Lazy Profile)"));
    }

    @Test
    public void testContractorAssignmentSortingPutsLazyAtBottom() {
        // Create Contractor A: Higher tier Diamond, but isLazy = true
        Contractor cA = new Contractor();
        cA.setContractorName("Contractor Diamond Lazy");
        cA.setMobile("9111111101");
        cA.setAltMobile("9111111102");
        cA.setDistrict("TestLazyDistrict");
        cA.setState("Maharashtra");
        cA.setPincode("999001");
        cA.setWorkCategories("Civil");
        cA.setStatus(ContractorStatus.ACTIVE);
        cA.setPackagePlan(PackagePlan.DIAMOND);
        cA.setPackageAmount(50000);
        cA.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cA.setGrade(5);
        cA.setLatitude(BigDecimal.valueOf(20.7453));
        cA.setLongitude(BigDecimal.valueOf(78.6022));
        cA.setIsLazy(true);
        cA = contractorRepo.save(cA);

        // Create Contractor B: Lower tier Silver, but isLazy = false
        Contractor cB = new Contractor();
        cB.setContractorName("Contractor Silver Active");
        cB.setMobile("9222222201");
        cB.setAltMobile("9222222202");
        cB.setDistrict("TestLazyDistrict");
        cB.setState("Maharashtra");
        cB.setPincode("999001");
        cB.setWorkCategories("Civil");
        cB.setStatus(ContractorStatus.ACTIVE);
        cB.setPackagePlan(PackagePlan.SILVER);
        cB.setPackageAmount(10000);
        cB.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        cB.setGrade(3);
        cB.setLatitude(BigDecimal.valueOf(20.7453));
        cB.setLongitude(BigDecimal.valueOf(78.6022));
        cB.setIsLazy(false);
        cB = contractorRepo.save(cB);
        final Long savedCaId = cA.getId();
        final Long savedCbId = cB.getId();

        List<SmartMatchingEngine.ScoredContractor> scored = matchingEngine.matchAndScore(
                "999001", "TestLazyDistrict", "Civil", 20.7453, 78.6022, null, 10);

        assertNotNull(scored);
        assertEquals(2, scored.size());

        // Find positions of cA and cB
        int posA = -1;
        int posB = -1;
        for (int i = 0; i < scored.size(); i++) {
            if (scored.get(i).contractor.getId().equals(savedCaId)) posA = i;
            if (scored.get(i).contractor.getId().equals(savedCbId)) posB = i;
        }

        assertTrue(posA != -1 && posB != -1);
        // Non-lazy contractor cB MUST be sorted above lazy contractor cA (even though cA is Diamond tier)
        assertTrue(posB < posA, "Non-lazy contractor must be sorted before lazy contractor");

        // Verify MatchedContractorResponse mapping
        List<MatchedContractorResponse> responses = matchingEngine.matchByPincodeAndDistrict(
                "999001", "TestLazyDistrict", "Civil", 20.7453, 78.6022, null);

        MatchedContractorResponse matchedA = responses.stream()
                .filter(r -> r.getId().equals(savedCaId))
                .findFirst().orElseThrow(AssertionError::new);
        assertTrue(matchedA.getIsLazy());
        assertEquals("Contractor Diamond Lazy", matchedA.getName());
        assertEquals("Contractor Diamond Lazy (Lazy Profile)", matchedA.getDisplayName());

        MatchedContractorResponse matchedB = responses.stream()
                .filter(r -> r.getId().equals(savedCbId))
                .findFirst().orElseThrow(AssertionError::new);
        assertFalse(matchedB.getIsLazy());
        assertEquals("Contractor Silver Active", matchedB.getName());
        assertEquals("Contractor Silver Active", matchedB.getDisplayName());
    }
}
