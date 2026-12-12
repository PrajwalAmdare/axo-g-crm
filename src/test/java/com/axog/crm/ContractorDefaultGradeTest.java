package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ContractorDefaultGradeTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private EmployeeRepository employeeRepo;

    private static final AtomicInteger SEQ = new AtomicInteger(200);

    private String uniqueMobile(String prefix) {
        long base = (System.currentTimeMillis() % 100000L) * 1000L + (SEQ.incrementAndGet() % 1000L);
        return prefix + String.format("%08d", base);
    }

    @Test
    @WithMockUser(username = "grade_test_superadmin", roles = { "SUPER_ADMIN" })
    public void testApprovedContractorRemainsZeroStarAcrossEditsUntilAdminSetsGrade() throws Exception {
        Employee admin = new Employee();
        admin.setName("Grade Test Superadmin");
        admin.setUsername("grade_test_superadmin");
        admin.setPassword("secret123");
        admin.setMobile(uniqueMobile("94"));
        admin.setRole(Role.SUPER_ADMIN);
        admin.setAssignedStates("Maharashtra");
        admin.setAssignedDistricts("ALL");
        admin.setIsActive(true);
        employeeRepo.saveAndFlush(admin);

        Contractor c = new Contractor();
        c.setContractorName("Zero Star Contractor");
        c.setMobile(uniqueMobile("95"));
        c.setAltMobile(uniqueMobile("96"));
        c.setPincode("440001");
        c.setDistrict("Nagpur");
        c.setState("Maharashtra");
        c.setStatus(ContractorStatus.PENDING_APPROVAL);
        c.setRegistrationStatus(RegistrationStatus.PENDING);
        c = contractorRepo.saveAndFlush(c);

        assertEquals(0, c.getGrade());

        // 1. Activate subscription and approve contractor
        Map<String, Object> subPayload = new HashMap<String, Object>();
        subPayload.put("plan", PackagePlan.GOLDEN.name());
        subPayload.put("amount", 1000);
        subPayload.put("discount", 0.0);
        subPayload.put("gst", 0.0);
        subPayload.put("startDate", LocalDate.now().toString());
        subPayload.put("expiryDate", LocalDate.now().plusDays(180).toString());
        subPayload.put("paymentReference", "Approval test");

        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/subscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(subPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(0));

        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(0));

        // 2. Edit contractor profile details and subscription -> grade must stay 0
        Map<String, Object> updatePayload = new HashMap<String, Object>();
        updatePayload.put("contractorName", "Updated Contractor Name");
        updatePayload.put("firmName", "Updated Firm");

        mockMvc.perform(put("/api/admin/contractors/" + c.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(0));

        subPayload.put("amount", 1200);
        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/subscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(subPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(0));

        mockMvc.perform(get("/api/admin/contractors/" + c.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(0));

        // 3. Explicit admin grade update changes grade to 4, and subsequent profile edits preserve 4
        Map<String, Object> gradePayload = new HashMap<String, Object>();
        gradePayload.put("grade", 4);
        gradePayload.put("reason", "Explicit admin rating");

        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/grade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gradePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(4));

        updatePayload.put("firmName", "Updated Firm Again");
        mockMvc.perform(put("/api/admin/contractors/" + c.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(4));
    }
}
