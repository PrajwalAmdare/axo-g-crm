package com.axog.crm;

import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.LeadAssignmentService;
import com.axog.crm.service.LeadService;
import com.axog.crm.service.SmartMatchingEngine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AssignedContractorStatusDisplayTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SmartMatchingEngine matchingEngine;

    @Autowired
    private LeadAssignmentService assignmentService;

    @Autowired
    private LeadService leadService;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private LeadAssignmentRepository assignRepo;

    @Autowired
    private EntityManager em;

    private Contractor createContractor(String name, String mobSuffix, ContractorStatus status, LocalDate expiry) {
        Contractor c = new Contractor();
        c.setContractorName(name);
        c.setFirmName(name + " Infra");
        c.setMobile("9777000" + mobSuffix);
        c.setAltMobile("9777100" + mobSuffix);
        c.setPincode("411042");
        c.setDistrict("StatusTestDist");
        c.setState("Maharashtra");
        c.setStatus(status);
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setPackageAmount(12000);
        c.setSubscriptionExpiry(expiry);
        c.setWorkCategories("Civil");
        c.setGrade(4);
        c.setLatitude(new BigDecimal("18.5100"));
        c.setLongitude(new BigDecimal("73.8560"));
        c.setIsLazy(false);
        return contractorRepo.save(c);
    }

    private LeadAssignment assign(Lead lead, Contractor c, AssignmentStatus status, ContractorAction action) {
        LeadAssignment a = new LeadAssignment();
        a.setLead(lead);
        a.setContractor(c);
        a.setStatus(status);
        a.setContractorAction(action);
        a.setPhoneRevealed(status == AssignmentStatus.ACCEPTED);
        a.setExpiresAt(LocalDateTime.now().plusHours(48));
        a.setAssignedBy("superadmin");
        return assignRepo.save(a);
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Expired, banned, and deactivated assigned contractors remain visible with status reasons")
    public void testInactiveAssignedContractorsStayVisibleWithReasons() throws Exception {
        Lead lead = new Lead();
        lead.setCustomerName("Status Test Customer");
        lead.setMobile("9666000111");
        lead.setAddress("Swargate");
        lead.setPincode("411042");
        lead.setDistrict("StatusTestDist");
        lead.setState("Maharashtra");
        lead.setConstructionWork("Civil");
        lead.setStatus(LeadStatus.HOT);
        lead.setAssignmentStatus(AssignmentStatus.ACCEPTED);
        lead.setLatitude(new BigDecimal("18.5018"));
        lead.setLongitude(new BigDecimal("73.8580"));
        lead.setCreatedBy("superadmin");
        lead = leadRepo.save(lead);

        Contractor cActive = createContractor("Active Raju", "101", ContractorStatus.ACTIVE, LocalDate.now().plusMonths(3));
        Contractor cExpiredEnum = createContractor("Expired Mahesh", "102", ContractorStatus.SUBSCRIPTION_EXPIRED, LocalDate.now().minusDays(10));
        Contractor cExpiredDate = createContractor("ExpiredByDate Suresh", "103", ContractorStatus.ACTIVE, LocalDate.now().minusDays(1));
        Contractor cBanned = createContractor("Banned Vicky", "104", ContractorStatus.BLOCKED, LocalDate.now().plusMonths(3));
        Contractor cDeactive = createContractor("Deactive Karan", "105", ContractorStatus.DEACTIVATED, LocalDate.now().plusMonths(3));
        Contractor cRecalledBanned = createContractor("Recalled Banned Ajay", "106", ContractorStatus.BLOCKED, LocalDate.now().plusMonths(3));

        assign(lead, cActive, AssignmentStatus.ACCEPTED, null);
        assign(lead, cExpiredEnum, AssignmentStatus.ACCEPTED, ContractorAction.SITE_FINAL);
        assign(lead, cExpiredDate, AssignmentStatus.SEND, null);
        assign(lead, cBanned, AssignmentStatus.ACCEPTED, null);
        assign(lead, cDeactive, AssignmentStatus.SEND, null);
        assign(lead, cRecalledBanned, AssignmentStatus.RECALLED, null);

        em.flush();
        em.clear();

        // 1. SmartMatchingEngine.getMatchedContractors must still return assigned inactive contractors
        List<MatchedContractorResponse> matched = matchingEngine.getMatchedContractors(lead.getId(), null);
        Map<Long, MatchedContractorResponse> byId = matched.stream()
                .collect(Collectors.toMap(MatchedContractorResponse::getId, m -> m));

        assertTrue(byId.containsKey(cActive.getId()));
        assertTrue(byId.containsKey(cExpiredEnum.getId()), "SUBSCRIPTION_EXPIRED assigned contractor must not disappear");
        assertTrue(byId.containsKey(cExpiredDate.getId()), "ACTIVE with past expiry assigned contractor must not disappear");
        assertTrue(byId.containsKey(cBanned.getId()), "BLOCKED assigned contractor must not disappear");
        assertTrue(byId.containsKey(cDeactive.getId()), "DEACTIVATED assigned contractor must not disappear");
        assertFalse(byId.containsKey(cRecalledBanned.getId()), "RECALLED inactive contractor should not stay in Match modal");

        assertNull(byId.get(cActive.getId()).getContractorStatusReason());
        assertTrue(Boolean.TRUE.equals(byId.get(cActive.getId()).getContractorAvailable()));

        assertEquals("Pack Expired", byId.get(cExpiredEnum.getId()).getContractorStatusReason());
        assertFalse(Boolean.TRUE.equals(byId.get(cExpiredEnum.getId()).getContractorAvailable()));
        assertTrue(Boolean.TRUE.equals(byId.get(cExpiredEnum.getId()).getAlreadyAssigned()));

        assertEquals(ContractorStatus.SUBSCRIPTION_EXPIRED, byId.get(cExpiredDate.getId()).getContractorStatus());
        assertEquals("Pack Expired", byId.get(cExpiredDate.getId()).getContractorStatusReason());
        assertFalse(Boolean.TRUE.equals(byId.get(cExpiredDate.getId()).getContractorAvailable()));

        assertEquals("Banned", byId.get(cBanned.getId()).getContractorStatusReason());
        assertFalse(Boolean.TRUE.equals(byId.get(cBanned.getId()).getContractorAvailable()));

        assertEquals("Deactive", byId.get(cDeactive.getId()).getContractorStatusReason());
        assertFalse(Boolean.TRUE.equals(byId.get(cDeactive.getId()).getContractorAvailable()));

        // 2. Assignment History (getAssignmentsForLead) must include status + reason for all assignments
        List<AssignmentResponse> assignments = assignmentService.getAssignmentsForLead(lead.getId());
        Map<Long, AssignmentResponse> assignByContractor = assignments.stream()
                .collect(Collectors.toMap(AssignmentResponse::getContractorId, a -> a));

        assertEquals("Pack Expired", assignByContractor.get(cExpiredEnum.getId()).getContractorStatusReason());
        assertEquals("Pack Expired", assignByContractor.get(cExpiredDate.getId()).getContractorStatusReason());
        assertEquals("Banned", assignByContractor.get(cBanned.getId()).getContractorStatusReason());
        assertEquals("Deactive", assignByContractor.get(cDeactive.getId()).getContractorStatusReason());
        assertEquals("Banned", assignByContractor.get(cRecalledBanned.getId()).getContractorStatusReason());

        // 3. LeadResponse must carry finalizedContractorStatusReason when SITE_FINAL contractor expired
        LeadResponse lr = leadService.getLeadById(lead.getId());
        assertEquals("Expired Mahesh", lr.getFinalizedContractorName());
        assertEquals("Pack Expired", lr.getFinalizedContractorStatusReason());

        // 4. Verify REST endpoints serialize contractorStatusReason cleanly
        mockMvc.perform(get("/api/admin/leads/" + lead.getId() + "/contractors").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].contractorStatusReason", hasItem("Pack Expired")))
                .andExpect(jsonPath("$.data[*].contractorStatusReason", hasItem("Banned")))
                .andExpect(jsonPath("$.data[*].contractorStatusReason", hasItem("Deactive")));

        mockMvc.perform(get("/api/admin/leads/" + lead.getId() + "/assignments").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].contractorStatusReason", hasItem("Pack Expired")))
                .andExpect(jsonPath("$.data[*].contractorStatusReason", hasItem("Banned")))
                .andExpect(jsonPath("$.data[*].contractorStatusReason", hasItem("Deactive")));
    }
}
