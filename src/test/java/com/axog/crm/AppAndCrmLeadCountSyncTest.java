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

import static org.hamcrest.Matchers.contains;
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

        // 1. Contractor App /leads returns 4 rows (3 active SEND/ACCEPTED + 1 EXPIRED for Not Accepted tab)
        //    and summary counters match active totalLeadsSent (3) while tracking expired (1) & unopenedPending (1)
        mockMvc.perform(get("/api/contractor/leads")
                        .with(user(contractorPrincipal).roles("CONTRACTOR"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(4)))
                .andExpect(jsonPath("$.summary.active").value(3))
                .andExpect(jsonPath("$.summary.pending").value(1))
                .andExpect(jsonPath("$.summary.accepted").value(2))
                .andExpect(jsonPath("$.summary.expired").value(1))
                .andExpect(jsonPath("$.summary.unopenedPending").value(1));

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
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.summary.active").value(2))
                .andExpect(jsonPath("$.summary.expired").value(1))
                .andExpect(jsonPath("$.summary.unopenedPending").value(0));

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

    private Employee createEmployee(String name, String username, String mobile, Role role, String districts) {
        Employee emp = new Employee();
        emp.setName(name);
        emp.setUsername(username);
        emp.setPassword("pass123");
        emp.setMobile(mobile);
        emp.setRole(role);
        emp.setAssignedDistricts(districts);
        emp.setIsActive(true);
        return employeeRepo.saveAndFlush(emp);
    }

    @Test
    @DisplayName("SmartMatchingEngine returns live assignment metrics instead of stale Contractor entity columns")
    public void testSmartMatchingReturnsLiveMetricsIgnoringStaleColumns() throws Exception {
        createEmployee("Match Sync SA", "match_sync_sa", "9222990001", Role.SUPER_ADMIN, "ALL");

        Contractor c = createContractor("0401");
        c.setDistrict("TestSyncDistrict");
        c.setPincode("499999");
        c.setTotalLeadsSent(99);
        c.setHotLeadsSent(88);
        c.setWarmLeadsSent(77);
        c.setColdLeadsSent(66);
        c.setTotalLeadsAccepted(55);
        c.setTotalInterestedLeads(44);
        c.setTotalFinals(33);
        c = contractorRepo.saveAndFlush(c);

        Contractor cZero = createContractor("0402");
        cZero.setDistrict("TestSyncDistrict");
        cZero.setPincode("499999");
        cZero.setTotalLeadsSent(12);
        cZero.setHotLeadsSent(5);
        cZero.setTotalFinals(4);
        cZero = contractorRepo.saveAndFlush(cZero);

        Lead lHotAccFinal = createLead("Match Hot Final", "0411", LeadStatus.HOT);
        Lead lWarmPend = createLead("Match Warm Pend", "0412", LeadStatus.WARM);
        Lead lColdExp = createLead("Match Cold Exp", "0413", LeadStatus.COLD);
        Lead lHotRec = createLead("Match Hot Rec", "0414", LeadStatus.HOT);

        assign(lHotAccFinal, c, AssignmentStatus.ACCEPTED, true, ContractorAction.SITE_FINAL);
        assign(lWarmPend, c, AssignmentStatus.SEND, false, null);
        assign(lColdExp, c, AssignmentStatus.EXPIRED, true, null);
        assign(lHotRec, c, AssignmentStatus.RECALLED, false, null);

        Lead targetLead = createLead("Target Match Lead", "0415", LeadStatus.HOT);
        targetLead.setDistrict("TestSyncDistrict");
        targetLead.setPincode("499999");
        targetLead = leadRepo.saveAndFlush(targetLead);

        em.flush();
        em.clear();

        mockMvc.perform(get("/api/admin/leads/" + targetLead.getId() + "/contractors")
                        .with(user("match_sync_sa").roles("SUPER_ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id == " + c.getId() + ")].totalLeadsSent", contains(2)))
                .andExpect(jsonPath("$.data[?(@.id == " + c.getId() + ")].totalLeadsAccepted", contains(1)))
                .andExpect(jsonPath("$.data[?(@.id == " + c.getId() + ")].hotLeadsSent", contains(1)))
                .andExpect(jsonPath("$.data[?(@.id == " + c.getId() + ")].warmLeadsSent", contains(1)))
                .andExpect(jsonPath("$.data[?(@.id == " + c.getId() + ")].coldLeadsSent", contains(0)))
                .andExpect(jsonPath("$.data[?(@.id == " + c.getId() + ")].totalInterestedLeads", contains(1)))
                .andExpect(jsonPath("$.data[?(@.id == " + c.getId() + ")].totalFinals", contains(1)))
                .andExpect(jsonPath("$.data[?(@.id == " + cZero.getId() + ")].totalLeadsSent", contains(0)))
                .andExpect(jsonPath("$.data[?(@.id == " + cZero.getId() + ")].hotLeadsSent", contains(0)))
                .andExpect(jsonPath("$.data[?(@.id == " + cZero.getId() + ")].totalFinals", contains(0)));
    }

    @Test
    @DisplayName("District-scoped Contractor Detail computes live totalFinals matching list view")
    public void testDistrictScopedContractorDetailComputesLiveTotalFinals() throws Exception {
        createEmployee("Sync Nagpur Admin", "sync_ngp_admin", "9222990002", Role.ADMIN, "Nagpur");
        createEmployee("Sync Pune Admin", "sync_pune_admin", "9222990003", Role.ADMIN, "Pune");

        Contractor multi = createContractor("0403");
        multi.setDistrict("Nagpur");
        multi.setServiceDistricts("Nagpur, Pune");
        multi.setTotalFinals(99);
        multi = contractorRepo.saveAndFlush(multi);

        Lead ngpLead = createLead("Ngp Sync Lead", "0416", LeadStatus.HOT);
        ngpLead.setDistrict("Nagpur");
        ngpLead = leadRepo.saveAndFlush(ngpLead);

        Lead puneLead = createLead("Pune Sync Lead", "0417", LeadStatus.WARM);
        puneLead.setDistrict("Pune");
        puneLead = leadRepo.saveAndFlush(puneLead);

        assign(ngpLead, multi, AssignmentStatus.ACCEPTED, false, ContractorAction.MEETING_FIXED);
        assign(puneLead, multi, AssignmentStatus.ACCEPTED, true, ContractorAction.SITE_FINAL);

        em.flush();
        em.clear();

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId())
                        .with(user("sync_ngp_admin").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedCount").value(1))
                .andExpect(jsonPath("$.data.acceptedCount").value(1))
                .andExpect(jsonPath("$.data.totalFinals").value(0));

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId())
                        .with(user("sync_pune_admin").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedCount").value(1))
                .andExpect(jsonPath("$.data.acceptedCount").value(1))
                .andExpect(jsonPath("$.data.totalInterestedLeads").value(1))
                .andExpect(jsonPath("$.data.totalFinals").value(1));
    }
}
