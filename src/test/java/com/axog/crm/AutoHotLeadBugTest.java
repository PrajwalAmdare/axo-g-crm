package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.*;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.LeadAssignmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AutoHotLeadBugTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadAssignmentRepository assignRepo;

    @Autowired
    private LeadAssignmentService assignmentService;

    @PersistenceContext
    private EntityManager em;

    private Contractor createTestContractor(String suffix) {
        Contractor c = new Contractor();
        c.setContractorName("Test Contractor " + suffix);
        c.setMobile("900099" + suffix);
        c.setAltMobile("900088" + suffix);
        c.setDistrict("Nagpur");
        c.setState("Maharashtra");
        c.setPincode("440001");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now().minusDays(2));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(180));
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        return contractorRepo.saveAndFlush(c);
    }

    private Lead createTestLead(LeadStatus status, String mobileSuffix) {
        Lead lead = new Lead();
        lead.setCustomerName("Lead " + status.name());
        lead.setMobile("912345" + mobileSuffix);
        lead.setDistrict("Nagpur");
        lead.setState("Maharashtra");
        lead.setAddress("123 Main Rd");
        lead.setConstructionWork("Painting");
        lead.setStatus(status);
        return leadRepo.saveAndFlush(lead);
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testEditingAnyLeadWithoutStatusPreservesStatus() throws Exception {
        int idx = 0;
        for (LeadStatus st : LeadStatus.values()) {
            idx++;
            Lead lead = createTestLead(st, String.format("01%02d", idx));
            em.clear();

            Map<String, Object> editReq = new HashMap<>();
            editReq.put("customerName", "Updated Name " + st.name());
            editReq.put("mobile", lead.getMobile());
            editReq.put("constructionWork", "Flooring");
            editReq.put("state", "Maharashtra");
            editReq.put("district", "Nagpur");
            editReq.put("address", "456 New Rd");

            mockMvc.perform(put("/api/admin/leads/" + lead.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(editReq)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.status").value(st.name()));

            em.flush();
            em.clear();
            Lead reloaded = leadRepo.findById(lead.getId()).orElse(null);
            assertNotNull(reloaded);
            assertEquals(st, reloaded.getStatus(), "Editing lead details must preserve status " + st);
        }
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testRecallRejectAndExpireDoNotForceNonHotLeadsToHot() {
        Contractor contractor = createTestContractor("7701");

        LeadStatus[] statusesToPreserve = {
                LeadStatus.WARM,
                LeadStatus.INTERESTED,
                LeadStatus.COLD,
                LeadStatus.PENDING,
                LeadStatus.POSTPONED,
                LeadStatus.WORK_STARTED,
                LeadStatus.SITE_FINAL
        };

        int seq = 0;
        for (LeadStatus st : statusesToPreserve) {
            seq++;
            Lead leadRecall = createTestLead(st, String.format("02%02d", seq));
            LeadAssignment assignRecall = new LeadAssignment();
            assignRecall.setLead(leadRecall);
            assignRecall.setContractor(contractor);
            assignRecall.setStatus(AssignmentStatus.SEND);
            assignRecall.setExpiresAt(LocalDateTime.now().plusHours(24));
            assignRecall = assignRepo.saveAndFlush(assignRecall);

            assignmentService.recallAssignment(assignRecall.getId());
            em.flush();
            em.clear();
            Lead reloadedRecall = leadRepo.findById(leadRecall.getId()).orElse(null);
            assertNotNull(reloadedRecall);
            assertEquals(st, reloadedRecall.getStatus(), "Recalling assignment must preserve status " + st);

            Lead leadReject = createTestLead(st, String.format("03%02d", seq));
            LeadAssignment assignReject = new LeadAssignment();
            assignReject.setLead(leadReject);
            assignReject.setContractor(contractor);
            assignReject.setStatus(AssignmentStatus.SEND);
            assignReject.setExpiresAt(LocalDateTime.now().plusHours(24));
            assignReject = assignRepo.saveAndFlush(assignReject);

            assignmentService.rejectLead(assignReject.getId(), contractor.getId(), "Not available");
            em.flush();
            em.clear();
            Lead reloadedReject = leadRepo.findById(leadReject.getId()).orElse(null);
            assertNotNull(reloadedReject);
            assertEquals(st, reloadedReject.getStatus(), "Rejecting assignment must preserve status " + st);

            Lead leadExpire = createTestLead(st, String.format("04%02d", seq));
            LeadAssignment assignExpire = new LeadAssignment();
            assignExpire.setLead(leadExpire);
            assignExpire.setContractor(contractor);
            assignExpire.setStatus(AssignmentStatus.SEND);
            assignExpire.setExpiresAt(LocalDateTime.now().minusHours(1));
            assignRepo.saveAndFlush(assignExpire);

            assignmentService.expireOldAssignments();
            em.flush();
            em.clear();
            Lead reloadedExpire = leadRepo.findById(leadExpire.getId()).orElse(null);
            assertNotNull(reloadedExpire);
            assertEquals(st, reloadedExpire.getStatus(), "Expiring assignment must preserve status " + st);
        }
    }

    @Test
    public void testLeadStatusConverterNormalizesAndDoesNotConvertToHot() {
        LeadStatusConverter converter = new LeadStatusConverter();
        assertEquals(LeadStatus.WARM, converter.convertToEntityAttribute(" warm "));
        assertEquals(LeadStatus.WORK_STARTED, converter.convertToEntityAttribute("work_started"));
        assertEquals(LeadStatus.INTERESTED, converter.convertToEntityAttribute("Interested"));
        assertEquals(LeadStatus.WARM, converter.convertToEntityAttribute("MEDIUM"));
        assertEquals(LeadStatus.COLD, converter.convertToEntityAttribute("LONG_TERM"));
        assertNotEquals(LeadStatus.HOT, converter.convertToEntityAttribute("UNKNOWN_LEGACY_STATUS"));
    }
}
