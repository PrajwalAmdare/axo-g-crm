package com.axog.crm;

import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ContractorWarningTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContractorRepository contractorRepo;

    private Contractor contractor;

    @BeforeEach
    public void setup() {
        contractor = new Contractor();
        contractor.setContractorName("Vikram Builders");
        contractor.setFirmName("Vikram Infrastructure");
        contractor.setMobile("9777766661");
        contractor.setAltMobile("9777766662");
        contractor.setPincode("440002");
        contractor.setDistrict("Nagpur");
        contractor.setState("Maharashtra");
        contractor.setStatus(ContractorStatus.ACTIVE);
        contractor.setPackagePlan(PackagePlan.DIAMOND);
        contractor.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        contractor.setIsLazy(false);
        contractor.setWarningLevel(0);
        contractor = contractorRepo.save(contractor);
    }

    @Test
    public void testEntityAndResponseWarningLevelContract() {
        Contractor c = new Contractor();
        c.setContractorName("Dev Sharma");
        assertEquals(0, c.getWarningLevel(), "Default warningLevel must be 0");

        c.setWarningLevel(2);
        ContractorResponse res = ContractorResponse.from(c);
        assertEquals(2, res.getWarningLevel(), "ContractorResponse must include warningLevel");
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminApiUpdateWarningLevelTo123AndClearWith0() throws Exception {
        Long id = contractor.getId();

        // 1. Update warning level to 1
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\": 1, \"reason\": \"First notice for missing site visit\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.warningLevel").value(1));

        Contractor updated1 = contractorRepo.findById(id).orElseThrow(AssertionError::new);
        assertEquals(1, updated1.getWarningLevel());

        // 2. Update warning level to 2 using alias /warning-level
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning-level")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\": 2, \"reason\": \"Second escalation\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.warningLevel").value(2));

        Contractor updated2 = contractorRepo.findById(id).orElseThrow(AssertionError::new);
        assertEquals(2, updated2.getWarningLevel());

        // 3. Update warning level to 3
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\": 3, \"reason\": \"Final warning before suspension\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.warningLevel").value(3));

        Contractor updated3 = contractorRepo.findById(id).orElseThrow(AssertionError::new);
        assertEquals(3, updated3.getWarningLevel());

        // 4. Setting warning level to 0 clears the warning
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\": 0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.warningLevel").value(0))
                .andExpect(jsonPath("$.message").value("Contractor warning cleared"));

        Contractor cleared = contractorRepo.findById(id).orElseThrow(AssertionError::new);
        assertEquals(0, cleared.getWarningLevel());
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminApiRangeValidation() throws Exception {
        Long id = contractor.getId();

        // 1. Negative warning level (-1) -> 400 Bad Request
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\": -1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // 2. Out of range warning level (4) -> 400 Bad Request
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\": 4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // 3. Out of range warning level (99) -> 400 Bad Request
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warningLevel\": 99}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // 4. Missing warning level -> 400 Bad Request
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testAdminApiAliasesAndQueryParamSupport() throws Exception {
        Long id = contractor.getId();

        // Query param PUT
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning?warningLevel=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.warningLevel").value(2));

        // PATCH support with JSON alias "warning_level"
        mockMvc.perform(patch("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warning_level\": 3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.warningLevel").value(3));

        // JSON alias "level"
        mockMvc.perform(put("/api/admin/contractors/" + id + "/warning")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.warningLevel").value(1));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testCrmListApiIncludesWarningLevel() throws Exception {
        contractor.setWarningLevel(2);
        contractorRepo.save(contractor);

        mockMvc.perform(get("/api/admin/contractors")
                        .param("district", "Nagpur")
                        .param("search", "Vikram"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].warningLevel").value(2));
    }

    @Test
    public void testContractorAppProfileIncludesWarningLevel() throws Exception {
        contractor.setWarningLevel(3);
        contractorRepo.save(contractor);

        mockMvc.perform(get("/api/contractor/profile")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("contractor_" + contractor.getId()).roles("CONTRACTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.warningLevel").value(3));
    }
}
