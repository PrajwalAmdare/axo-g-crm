package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.*;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AppAndCrmLeadCountSyncTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private LeadAssignmentRepository assignRepo;

    @PersistenceContext
    private EntityManager em;

    private Contractor createContractor(String suffix) {
        Contractor c = new Contractor();
        c.setContractorName("Sync Contractor " + suffix);
        c.setFirmName("Sync Builders");
        c.setMobile("922211" + suffix);
        c.setAltMobile("922222" + suffix);
        c.setDistrict("Nagpur");
        c.setState("Maharashtra");
        c.setPincode("440001");
        c.setWorkCategories("Painting");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now().minusDays(2));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(180));
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        return contractorRepo.saveAndFlush(c);
    }

    private Lead createLead(String name, String suffix, LeadStatus status) {
        Lead l = new Lead();
        l.setCustomerName(name);
        l.setMobile("922233" + suffix);
        l.setDistrict("Nagpur");
        l.setState("Maharashtra");
        l.setAddress("10 Sync Street");
        l.setConstructionWork("Painting");
        l.setStatus(status);
        return leadRepo.saveAndFlush(l);
    }

    private LeadAssignment assign(Lead lead, Contractor c, AssignmentStatus status, boolean interested, ContractorAction action) {
        LeadAssignment a = new LeadAssignment();
        a.setLead(lead);
        a.setContractor(c);
        a.setStatus(status);
        a.setIsInterested(interested);
        a.setContractorAction(action);
        a.setPhoneRevealed(status == AssignmentStatus.ACCEPTED);
        if (status == AssignmentStatus.ACCEPTED) {
            a.setAcceptedAt(LocalDateTime.now());
        }
        a.setExpiresAt(LocalDateTime.now().plusHours(48));
        return assignRepo.saveAndFlush(a);
    }

    @Test
    @DisplayName("Contractor App and CRM show identical real-time Total Leads across active/recalled/expired and all LeadStatuses")
    public void testAppAndCrmLeadCountsMatchInRealTime() throws Exception {
        Employee superAdmin = new Employee();
        superAdmin.setName("Sync SuperAdmin");
        superAdmin.setUsername("sync_superadmin");
        superAdmin.setPassword("secret");
        superAdmin.setMobile("9222000001");
        superAdmin.setRole(Role.SUPER_ADMIN);
        superAdmin.setAssignedDistricts("ALL");
        superAdmin.setAssignedStates("ALL");
        superAdmin.setIsActive(true);
        employeeRepo.saveAndFlush(superAdmin);

        Contractor c = createContractor("0101");

        Lead lHot = createLead("Sync Hot", "0101", LeadStatus.HOT);
        Lead lWarm = createLead("Sync Warm", "0102", LeadStatus.WARM);
        Lead lInterested = createLead("Sync Interested", "0103", LeadStatus.INTERESTED);
        Lead lColdRecalled = createLead("Sync Recalled Cold", "0104", LeadStatus.COLD);
        Lead lFinalExpired = createLead("Sync Expired Final", "0105", LeadStatus.SITE_FINAL);

        LeadAssignment aHotSend = assign(lHot, c, AssignmentStatus.SEND, false, null);
        LeadAssignment aWarmAcc = assign(lWarm, c, AssignmentStatus.ACCEPTED, false, ContractorAction.CALLED);
        assign(lInterested, c, AssignmentStatus.ACCEPTED, true, ContractorAction.MEETING_FIXED);
        assign(lColdRecalled, c, AssignmentStatus.RECALLED, false, null);
        assign(lFinalExpired, c, AssignmentStatus.EXPIRED, true, ContractorAction.SITE_FINAL);

        em.flush();
        em.clear();

        String contractorPrincipal = "contractor_" + c.getId();

        // 1. Contractor App /leads returns only 3 active leads (SEND/ACCEPTED)
        mockMvc.perform(get("/api/contractor/leads")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)));

        // 2. Contractor App /profile matches App /leads in real time
        mockMvc.perform(get("/api/contractor/profile")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalLeadsSent").value(3))
                .andExpect(jsonPath("$.data.hotLeadsSent").value(1))
                .andExpect(jsonPath("$.data.warmLeadsSent").value(1))
                .andExpect(jsonPath("$.data.coldLeadsSent").value(0))
                .andExpect(jsonPath("$.data.interestedLeadsSent").value(1))
                .andExpect(jsonPath("$.data.totalLeadsAccepted").value(2))
                .andExpect(jsonPath("$.data.interestedCount").value(1))
                .andExpect(jsonPath("$.data.totalFinals").value(0));

        // 3. Contractor App /leads/interested excludes EXPIRED row and matches interestedCount (1)
        mockMvc.perform(get("/api/contractor/leads/interested")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        // 4. CRM Contractor Detail & List match App counts (3 total active, 2 accepted, 1 interested)
        mockMvc.perform(get("/api/admin/contractors/" + c.getId())
                        .with(user("sync_superadmin").roles("SUPER_ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedCount").value(3))
                .andExpect(jsonPath("$.data.totalLeadsSent").value(3))
                .andExpect(jsonPath("$.data.acceptedCount").value(2))
                .andExpect(jsonPath("$.data.totalLeadsAccepted").value(2))
                .andExpect(jsonPath("$.data.totalInterestedLeads").value(1))
                .andExpect(jsonPath("$.data.hotLeadsCount").value(1))
                .andExpect(jsonPath("$.data.hotLeadsSent").value(1))
                .andExpect(jsonPath("$.data.warmLeadsCount").value(1))
                .andExpect(jsonPath("$.data.coldLeadsCount").value(0))
                .andExpect(jsonPath("$.data.interestedLeadsSent").value(1));

        mockMvc.perform(get("/api/admin/contractors")
                        .param("search", "Sync Contractor 0101")
                        .with(user("sync_superadmin").roles("SUPER_ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].assignedCount").value(3))
                .andExpect(jsonPath("$.data.content[0].totalLeadsSent").value(3))
                .andExpect(jsonPath("$.data.content[0].acceptedCount").value(2))
                .andExpect(jsonPath("$.data.content[0].totalInterestedLeads").value(1));

        // 5. Real-time sync after contractor rejects an active lead -> both App and CRM drop from 3 to 2 immediately
        mockMvc.perform(post("/api/contractor/leads/" + aHotSend.getId() + "/reject")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Too busy\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/contractor/leads")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(get("/api/contractor/profile")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalLeadsSent").value(2))
                .andExpect(jsonPath("$.data.hotLeadsSent").value(0))
                .andExpect(jsonPath("$.data.warmLeadsSent").value(1))
                .andExpect(jsonPath("$.data.totalLeadsAccepted").value(2));

        mockMvc.perform(get("/api/admin/contractors/" + c.getId())
                        .with(user("sync_superadmin").roles("SUPER_ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedCount").value(2))
                .andExpect(jsonPath("$.data.totalLeadsSent").value(2))
                .andExpect(jsonPath("$.data.acceptedCount").value(2))
                .andExpect(jsonPath("$.data.totalLeadsAccepted").value(2))
                .andExpect(jsonPath("$.data.hotLeadsCount").value(0));

        // Ensure KPI block in detail.jsp uses assignedCount/totalLeadsSent rather than hot+warm+cold
        mockMvc.perform(post("/api/contractor/leads/" + aWarmAcc.getId() + "/mark-interested")
                        .with(user(contractorPrincipal).roles("CONTRACTOR")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/contractor/profile")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.interestedCount").value(2));

        mockMvc.perform(get("/api/admin/contractors/" + c.getId())
                        .with(user("sync_superadmin").roles("SUPER_ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalInterestedLeads").value(2));
    }

    @Test
    @DisplayName("Contractor App /leads default size returns >20 active leads matching totalLeadsSent")
    public void testAppLeadsDefaultSizeReturnsMoreThanTwentyActiveLeads() throws Exception {
        Contractor c = createContractor("0202");
        for (int i = 1; i <= 22; i++) {
            Lead l = createLead("Bulk Lead " + i, String.format("03%02d", i), LeadStatus.HOT);
            assign(l, c, AssignmentStatus.SEND, false, null);
        }

        em.flush();
        em.clear();

        String contractorPrincipal = "contractor_" + c.getId();

        mockMvc.perform(get("/api/contractor/leads")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(22)));

        mockMvc.perform(get("/api/contractor/profile")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalLeadsSent").value(22));
    }
}
