package com.axog.crm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class LeadReassignmentTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private ContractorRepository contractorRepo;

        @Autowired
        private LeadRepository leadRepo;

        @Autowired
        private LeadAssignmentRepository assignRepo;

        @Autowired
        private JwtTokenProvider jwtTokenProvider;

        @Test
        public void testReassignLeadAfterContractorReject() throws Exception {
                // Generate JWT token for admin and contractor
                String adminToken = jwtTokenProvider.generateToken("superadmin", "SUPER_ADMIN", "");

                // 1. Create a test contractor (with clean up first)
                String mobile = "9000000001";
                java.util.Optional<Contractor> existingContractor = contractorRepo.findByMobile(mobile);
                if (existingContractor.isPresent()) {
                        Contractor oldContractor = existingContractor.get();
                        java.util.List<LeadAssignment> oldAssignments = assignRepo
                                        .findByContractorIdOrderByCreatedAtDesc(oldContractor.getId());
                        for (LeadAssignment oldAssign : oldAssignments) {
                                assignRepo.delete(oldAssign);
                        }
                        assignRepo.flush();
                        contractorRepo.delete(oldContractor);
                        contractorRepo.flush();
                }

                Contractor contractor = new Contractor();
                contractor.setContractorName("Reassign Test Contractor");
                contractor.setMobile(mobile);
                contractor.setAltMobile("2222233333");
                contractor.setDistrict("Nagpur");
                contractor.setState("Maharashtra");
                contractor.setPincode("440001");
                contractor.setPackagePlan(PackagePlan.PREMIUM);
                contractor.setSubscriptionStart(LocalDate.now().minusDays(5));
                contractor.setSubscriptionExpiry(LocalDate.now().plusDays(360));
                contractor.setStatus(ContractorStatus.ACTIVE);
                contractor.setRegistrationStatus(RegistrationStatus.APPROVED);
                contractor = contractorRepo.save(contractor);

                String contractorToken = jwtTokenProvider.generateToken("contractor_" + contractor.getId(),
                                "CONTRACTOR", "");

                // 2. Create a Lead
                Lead lead = new Lead();
                lead.setCustomerName("Lead Reassign Customer");
                lead.setMobile("9888877777");
                lead.setDistrict("Nagpur");
                lead.setState("Maharashtra");
                lead.setAddress("Some Address in Nagpur");
                lead.setPincode("440001");
                lead.setConstructionWork("Civil");
                lead.setStatus(LeadStatus.UNASSIGNED);
                lead = leadRepo.save(lead);

                // 3. Admin assigns lead to Contractor
                Map<String, Object> assignReq = new HashMap<>();
                assignReq.put("contractorIds", Arrays.asList(contractor.getId()));
                assignReq.put("note", "Initial assignment");

                mockMvc.perform(post("/api/admin/leads/" + lead.getId() + "/assign")
                                .header("Authorization", "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(assignReq)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true));

                // Verify assignment exists and is active (SEND)
                List<LeadAssignment> initialAssignments = assignRepo.findByLeadIdOrderByCreatedAtDesc(lead.getId());
                assertEquals(1, initialAssignments.size());
                LeadAssignment initialAssign = initialAssignments.get(0);
                assertEquals(AssignmentStatus.SEND, initialAssign.getStatus());
                assertEquals(contractor.getId(), initialAssign.getContractor().getId());

                // Hold the initial createdAt to compare later
                java.time.LocalDateTime firstCreatedAt = initialAssign.getCreatedAt();

                // 4. Contractor rejects the lead
                Map<String, String> rejectReq = new HashMap<>();
                rejectReq.put("reason", "Too busy");

                mockMvc.perform(post("/api/contractor/leads/" + initialAssign.getId() + "/reject")
                                .header("Authorization", "Bearer " + contractorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(rejectReq)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true));

                // Verify assignment status changed to RECALLED
                LeadAssignment rejectedAssign = assignRepo.findById(initialAssign.getId()).orElse(null);
                assertNotNull(rejectedAssign);
                assertEquals(AssignmentStatus.RECALLED, rejectedAssign.getStatus());

                // Wait brief moment to guarantee time difference if clock is fast
                Thread.sleep(100);

                // 5. Admin assigns the SAME lead to the SAME contractor again
                Map<String, Object> reassignReq = new HashMap<>();
                reassignReq.put("contractorIds", Arrays.asList(contractor.getId()));
                reassignReq.put("note", "Second assignment effort");

                mockMvc.perform(post("/api/admin/leads/" + lead.getId() + "/assign")
                                .header("Authorization", "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(reassignReq)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true));

                // Verify that the record was updated in-place (ID remains the same, preserving
                // metrics/counts)
                List<LeadAssignment> postReassignAssignments = assignRepo
                                .findByLeadIdOrderByCreatedAtDesc(lead.getId());
                assertEquals(1, postReassignAssignments.size()); // strictly 1 record
                LeadAssignment updatedAssign = postReassignAssignments.get(0);

                // Assertions for preservation & sorting
                assertEquals(initialAssign.getId(), updatedAssign.getId()); // ✅ ID preserved (keeps count correct!)
                assertEquals(AssignmentStatus.SEND, updatedAssign.getStatus()); // active again
                assertEquals("Second assignment effort", updatedAssign.getContractorNote());
                assertTrue(updatedAssign.getCreatedAt().isAfter(firstCreatedAt)); // ✅ fresh sorting timestamp!

                // 6. Contractor retrieves their leads list, lead must be returned at the top
                mockMvc.perform(get("/api/contractor/leads")
                                .header("Authorization", "Bearer " + contractorToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true))
                                .andExpect(jsonPath("$.data[0].id").value(updatedAssign.getId()))
                                .andExpect(jsonPath("$.data[0].customerName").value("Lead Reassign Customer"))
                                .andExpect(jsonPath("$.data[0].assignmentStatus").value("SEND"));
        }
}
