package com.axog.crm;
import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.dto.response.EmployeePerformanceResponse;
import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.*;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.EmployeePerformanceService;
import com.axog.crm.service.LeadAssignmentService;
import com.axog.crm.service.SmartMatchingEngine;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CrmUpdatesDec14Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private LeadAssignmentRepository assignRepo;

    @Autowired
    private SmartMatchingEngine matchingEngine;

    @Autowired
    private EmployeePerformanceService performanceService;

    @Autowired
    private LeadAssignmentService assignmentService;

    @PersistenceContext
    private EntityManager em;

    private Lead buildLead(String name, String mobile, String district, LeadStatus status) {
        Lead l = new Lead();
        l.setCustomerName(name);
        l.setMobile(mobile);
        l.setAddress("Main Road, " + district);
        l.setPincode("440001");
        l.setDistrict(district);
        l.setState("Maharashtra");
        l.setConstructionWork("Civil");
        l.setStatus(status);
        l.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        l.setCreatedBy("superadmin");
        return leadRepo.saveAndFlush(l);
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Note Bug Fix: Blank note in status update or detail edit does not erase existing lead note")
    public void testNotePreservedOnBlankStatusAndDetailUpdates() throws Exception {
        Lead lead = buildLead("Note Customer", "9911000101", "Nagpur", LeadStatus.WARM);

        // 1. Save an initial note via status update
        Map<String, Object> statusReq = new HashMap<>();
        statusReq.put("status", "WARM");
        statusReq.put("note", "Client requested evening callback");
        mockMvc.perform(put("/api/admin/leads/" + lead.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.note").value("Client requested evening callback"));

        // 2. Simulate accidental double-click / blank status submit -> note must NOT be wiped
        Map<String, Object> blankNoteReq = new HashMap<>();
        blankNoteReq.put("status", "HOT");
        blankNoteReq.put("note", "   ");
        mockMvc.perform(put("/api/admin/leads/" + lead.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(blankNoteReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("HOT"))
                .andExpect(jsonPath("$.data.note").value("Client requested evening callback"));

        // 3. Edit lead details without note field -> existing note preserved
        Map<String, Object> editReq = new HashMap<>();
        editReq.put("customerName", "Note Customer Updated");
        mockMvc.perform(put("/api/admin/leads/" + lead.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(editReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.customerName").value("Note Customer Updated"))
                .andExpect(jsonPath("$.data.note").value("Client requested evening callback"));

        // 4. Status history fast DTO projection returns ordered entries cleanly
        mockMvc.perform(get("/api/admin/leads/" + lead.getId() + "/history")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].toStatus").value("HOT"))
                .andExpect(jsonPath("$.data[1].note").value("Client requested evening callback"));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Work Tracking: fast count endpoint and Status+Month update without wiping follow-up or construction work")
    public void testWorkTrackingCountAndStatusMonthUpdate() throws Exception {
        Lead lead = buildLead("WT Status Lead", "9911000201", "Nagpur", LeadStatus.HOT);
        lead.setWorkDate("06/2026");
        lead.setFollowUpDate(LocalDate.of(2026, 6, 15));
        lead.setNote("Existing WT Note");
        lead = leadRepo.saveAndFlush(lead);
        em.clear();

        mockMvc.perform(get("/api/admin/leads/work-tracking/count")
                        .param("date", "06/2026")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/admin/leads/work-tracking")
                        .param("date", "2026-06")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(lead.getId().intValue())));

        // Work Tracking Edit Modal update: Change Status + Work Month directly
        Map<String, Object> wtEditReq = new HashMap<>();
        wtEditReq.put("status", "INTERESTED");
        wtEditReq.put("workDate", "08/2026");

        mockMvc.perform(put("/api/admin/leads/" + lead.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wtEditReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INTERESTED"))
                .andExpect(jsonPath("$.data.workDate").value("08/2026"))
                .andExpect(jsonPath("$.data.constructionWork").value("Civil"))
                .andExpect(jsonPath("$.data.note").value("Existing WT Note"))
                .andExpect(jsonPath("$.data.followUpDate").value("15/06/2026"));

        mockMvc.perform(get("/api/admin/leads/work-tracking")
                        .param("date", "2026-08")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id==" + lead.getId() + ")].status", hasItem("INTERESTED")));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Matched Contractors: Same-district contractors always rank ahead of other-district contractors")
    public void testSameDistrictRankedBeforeOtherDistrict() throws Exception {
        Lead lead = buildLead("District Sort Lead", "9911000301", "TestLocalDist", LeadStatus.HOT);
        lead.setLatitude(new BigDecimal("21.1458"));
        lead.setLongitude(new BigDecimal("79.0882"));
        lead = leadRepo.saveAndFlush(lead);

        // Other-district contractor (Diamond, very close coordinates, serves TestLocalDist)
        Contractor otherDistContractor = new Contractor();
        otherDistContractor.setContractorName("Other District Diamond");
        otherDistContractor.setMobile("9911000311");
        otherDistContractor.setAltMobile("9911000312");
        otherDistContractor.setPincode("442001");
        otherDistContractor.setDistrict("WardhaOtherTest");
        otherDistContractor.setServiceDistricts("WardhaOtherTest,TestLocalDist");
        otherDistContractor.setState("Maharashtra");
        otherDistContractor.setStatus(ContractorStatus.ACTIVE);
        otherDistContractor.setPackagePlan(PackagePlan.DIAMOND);
        otherDistContractor.setSubscriptionExpiry(LocalDate.now().plusMonths(3));
        otherDistContractor.setGrade(5);
        otherDistContractor.setLatitude(new BigDecimal("21.1460"));
        otherDistContractor.setLongitude(new BigDecimal("79.0885"));
        otherDistContractor.setIsLazy(false);
        otherDistContractor = contractorRepo.saveAndFlush(otherDistContractor);

        // Same-district contractor (Copper, farther away, even lazy -> still same district)
        Contractor sameDistContractor = new Contractor();
        sameDistContractor.setContractorName("Local District Copper");
        sameDistContractor.setMobile("9911000321");
        sameDistContractor.setAltMobile("9911000322");
        sameDistContractor.setPincode("440022");
        sameDistContractor.setDistrict("TestLocalDist");
        sameDistContractor.setState("Maharashtra");
        sameDistContractor.setStatus(ContractorStatus.ACTIVE);
        sameDistContractor.setPackagePlan(PackagePlan.COPPER);
        sameDistContractor.setSubscriptionExpiry(LocalDate.now().plusMonths(3));
        sameDistContractor.setGrade(3);
        sameDistContractor.setLatitude(new BigDecimal("21.2500"));
        sameDistContractor.setLongitude(new BigDecimal("79.2500"));
        sameDistContractor.setIsLazy(false);
        sameDistContractor = contractorRepo.saveAndFlush(sameDistContractor);

        // Assign same-district contractor first (older) and other-district contractor second (newer)
        // Assigned Contractors list must still place same-district contractor ahead of Other District
        LeadAssignment laSame = new LeadAssignment();
        laSame.setLead(lead);
        laSame.setContractor(sameDistContractor);
        laSame.setStatus(AssignmentStatus.SEND);
        laSame.setExpiresAt(LocalDateTime.now().plusHours(48));
        laSame.setAssignedBy("superadmin");
        laSame.setCreatedAt(LocalDateTime.now().minusMinutes(10));
        assignRepo.saveAndFlush(laSame);

        LeadAssignment laOther = new LeadAssignment();
        laOther.setLead(lead);
        laOther.setContractor(otherDistContractor);
        laOther.setStatus(AssignmentStatus.SEND);
        laOther.setExpiresAt(LocalDateTime.now().plusHours(48));
        laOther.setAssignedBy("superadmin");
        laOther.setCreatedAt(LocalDateTime.now());
        assignRepo.saveAndFlush(laOther);

        em.flush();
        em.clear();

        List<MatchedContractorResponse> matched = matchingEngine.getMatchedContractors(lead.getId(), "ACTIVE");
        int sameIdx = -1;
        int otherIdx = -1;
        for (int i = 0; i < matched.size(); i++) {
            MatchedContractorResponse m = matched.get(i);
            if (m.getId().equals(sameDistContractor.getId())) {
                sameIdx = i;
                assertFalse(Boolean.TRUE.equals(m.getOtherDistrict()), "Same-district contractor must have otherDistrict=false");
            } else if (m.getId().equals(otherDistContractor.getId())) {
                otherIdx = i;
                assertTrue(Boolean.TRUE.equals(m.getOtherDistrict()), "Cross-district contractor must have otherDistrict=true");
                assertEquals("WardhaOtherTest", m.getDistrict());
            }
        }

        assertTrue(sameIdx != -1 && otherIdx != -1, "Both contractors must appear in matched results");
        assertTrue(sameIdx < otherIdx,
                "Same-district contractor (idx=" + sameIdx + ") must rank BEFORE other-district contractor (idx=" + otherIdx + ")");

        List<AssignmentResponse> assignments = assignmentService.getAssignmentsForLead(lead.getId());
        assertEquals(2, assignments.size());
        assertFalse(Boolean.TRUE.equals(assignments.get(0).getOtherDistrict()), "Same-district assignment must appear before Other District");
        assertEquals("TestLocalDist", assignments.get(0).getContractorDistrict());
        assertTrue(Boolean.TRUE.equals(assignments.get(1).getOtherDistrict()), "Other-district assignment must appear below");
        assertEquals("WardhaOtherTest", assignments.get(1).getContractorDistrict());
    }

    @Test
    @WithMockUser(username = "perf_test_emp", roles = {"ADMIN"})
    @DisplayName("Performance Metrics: tracks reminders cleared and Not Interested + Site Work Start per employee")
    public void testPerformanceTracksRemindersClearedAndNotInterestedWithSiteStart() throws Exception {
        Employee emp = new Employee();
        emp.setName("Perf Tester");
        emp.setUsername("perf_test_emp");
        emp.setMobile("9911000499");
        emp.setPassword("secret");
        emp.setRole(Role.ADMIN);
        emp.setAssignedStates("ALL");
        emp.setAssignedDistricts("ALL");
        emp.setIsActive(true);
        employeeRepo.saveAndFlush(emp);

        Lead leadWithReminder = buildLead("Reminder Lead", "9911000401", "Nagpur", LeadStatus.WARM);
        leadWithReminder.setFollowUpDate(LocalDate.now());
        leadWithReminder = leadRepo.saveAndFlush(leadWithReminder);

        Lead leadNoReminder = buildLead("No Reminder Lead", "9911000402", "Nagpur", LeadStatus.HOT);
        Lead leadWorkStart = buildLead("Work Start Lead", "9911000403", "Nagpur", LeadStatus.INTERESTED);
        Lead leadSiteFinal = buildLead("Site Final Lead", "9911000404", "Nagpur", LeadStatus.HOT);
        em.flush();
        em.clear();

        // 1. Clear an existing reminder + move to NOT_INTERESTED -> reminderCleared=1, NI=1
        Map<String, Object> clearReq = new HashMap<>();
        clearReq.put("status", "NOT_INTERESTED");
        clearReq.put("clearFollowUpDate", true);
        mockMvc.perform(put("/api/admin/leads/" + leadWithReminder.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clearReq)))
                .andExpect(status().isOk());

        // 2. Call clearFollowUpDate=true on a lead with NO reminder -> must NOT count as reminder cleared
        Map<String, Object> noopClearReq = new HashMap<>();
        noopClearReq.put("status", "WARM");
        noopClearReq.put("clearFollowUpDate", true);
        mockMvc.perform(put("/api/admin/leads/" + leadNoReminder.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noopClearReq)))
                .andExpect(status().isOk());

        // 3. Move another customer to WORK_STARTED -> separate workStartedCount
        Map<String, Object> workStartReq = new HashMap<>();
        workStartReq.put("status", "WORK_STARTED");
        mockMvc.perform(put("/api/admin/leads/" + leadWorkStart.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(workStartReq)))
                .andExpect(status().isOk());

        // 4. Move another customer to SITE_FINAL -> separate siteFinalCount
        Map<String, Object> siteFinalReq = new HashMap<>();
        siteFinalReq.put("status", "SITE_FINAL");
        mockMvc.perform(put("/api/admin/leads/" + leadSiteFinal.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(siteFinalReq)))
                .andExpect(status().isOk());

        em.flush();
        em.clear();

        List<EmployeePerformanceResponse> perfs = performanceService.getPerformance("day", null, null);
        EmployeePerformanceResponse mine = perfs.stream()
                .filter(p -> "perf_test_emp".equals(p.getUsername()))
                .findFirst()
                .orElseThrow(AssertionError::new);

        assertEquals(4L, mine.getStatusUpdates());
        assertEquals(1L, mine.getRemindersCleared(), "Only leads that actually had a reminder count when cleared");
        assertEquals(1L, mine.getNotInterestedCount(), "Not Interested metric is counted separately");
        assertEquals(1L, mine.getNotInterestedOnlyCount());
        assertEquals(1L, mine.getWorkStartedCount(), "Work Started metric is counted separately");
        assertEquals(1L, mine.getSiteWorkStartCount());
        assertEquals(1L, mine.getSiteFinalCount(), "Site Final metric is counted separately");
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Point 8: Approved contractor keeps 0-Star default and editing any detail never resets packageAmount/other fields to defaults")
    public void testApprovedContractorKeepsZeroStarsAndPreservesAllDetailsOnUpdate() throws Exception {
        Contractor c = new Contractor();
        c.setContractorName("Point 8 Contractor");
        c.setFirmName("Point 8 Infra");
        c.setMobile("9911000501");
        c.setAltMobile("9911000502");
        c.setEmail("p8@example.com");
        c.setPincode("440001");
        c.setDistrict("Nagpur");
        c.setState("Maharashtra");
        c.setArea("Sadar");
        c.setHomeAddress("12 Civil Lines");
        c.setOfficeAddress("34 Sitabuldi");
        c.setLatitude(new BigDecimal("21.1458000"));
        c.setLongitude(new BigDecimal("79.0882000"));
        c.setWorkCategories("Civil,Painting");
        c.setWorkingPattern("With Material");
        c.setExperienceYears(8);
        c.setServiceDistricts("Wardha");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setPackageAmount(15000);
        c.setPackageDiscount(500.0);
        c.setPackageGst(18.0);
        c.setSubscriptionStart(LocalDate.now());
        c.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
        c.setStatus(ContractorStatus.PENDING_APPROVAL);
        c.setRegistrationStatus(RegistrationStatus.PENDING);
        c.setGrade(0);
        c = contractorRepo.saveAndFlush(c);
        em.clear();

        // 1. Approve contractor -> must stay 0-Star
        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.grade").value(0));

        // 2. Partial profile update (e.g. only firmName updated, packageAmount/grade omitted)
        // Previously ContractorCreateRequest defaulted packageAmount=0, wiping 15000 to 0!
        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("firmName", "Point 8 Updated Infra");

        mockMvc.perform(put("/api/admin/contractors/" + c.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(partialUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firmName").value("Point 8 Updated Infra"))
                .andExpect(jsonPath("$.data.grade").value(0))
                .andExpect(jsonPath("$.data.packageAmount").value(15000))
                .andExpect(jsonPath("$.data.packageDiscount").value(500.0))
                .andExpect(jsonPath("$.data.packageGst").value(18.0))
                .andExpect(jsonPath("$.data.packagePlan").value("GOLDEN"))
                .andExpect(jsonPath("$.data.experienceYears").value(8))
                .andExpect(jsonPath("$.data.workingPattern").value("With Material"))
                .andExpect(jsonPath("$.data.serviceDistricts").value("Wardha"));

        // 3. Explicit admin grade update sets 4-Star and stays 4-Star across future edits
        Map<String, Object> gradeReq = new HashMap<>();
        gradeReq.put("grade", 4);
        gradeReq.put("reason", "Admin rating");
        mockMvc.perform(put("/api/admin/contractors/" + c.getId() + "/grade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gradeReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.grade").value(4));

        Map<String, Object> anotherEdit = new HashMap<>();
        anotherEdit.put("contractorName", "Point 8 Renamed");
        mockMvc.perform(put("/api/admin/contractors/" + c.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(anotherEdit)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contractorName").value("Point 8 Renamed"))
                .andExpect(jsonPath("$.data.grade").value(4))
                .andExpect(jsonPath("$.data.packageAmount").value(15000));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Point 9: Smart Matching inline edit updates lead details + status/history + refreshes district matching")
    public void testSmartMatchingInlineLeadEditAndReMatch() throws Exception {
        Lead lead = buildLead("Matching Call Customer", "9911000601", "OldDistTest", LeadStatus.WARM);
        lead.setNote("Initial Smart Matching Note");
        lead.setWorkDate("05/2026");
        lead = leadRepo.saveAndFlush(lead);

        Contractor targetContractor = new Contractor();
        targetContractor.setContractorName("New District Matched Builder");
        targetContractor.setMobile("9911000699");
        targetContractor.setAltMobile("9911000698");
        targetContractor.setPincode("411001");
        targetContractor.setDistrict("PuneMatchTest");
        targetContractor.setState("Maharashtra");
        targetContractor.setStatus(ContractorStatus.ACTIVE);
        targetContractor.setPackagePlan(PackagePlan.GOLDEN);
        targetContractor.setSubscriptionExpiry(LocalDate.now().plusMonths(3));
        targetContractor.setGrade(0);
        targetContractor.setLatitude(new BigDecimal("18.5204"));
        targetContractor.setLongitude(new BigDecimal("73.8567"));
        targetContractor.setIsLazy(false);
        targetContractor = contractorRepo.saveAndFlush(targetContractor);
        em.flush();
        em.clear();

        // 1. Update core fields exactly as Smart Matching inline Edit modal does (status omitted so transition logs cleanly)
        Map<String, Object> detailsPayload = new HashMap<>();
        detailsPayload.put("customerName", "Matching Call Updated");
        detailsPayload.put("mobile", "9911000601");
        detailsPayload.put("constructionWork", "Commercial");
        detailsPayload.put("budget", "45 Lakhs");
        detailsPayload.put("source", "Phone Call");
        detailsPayload.put("state", "Maharashtra");
        detailsPayload.put("district", "PuneMatchTest");
        detailsPayload.put("pincode", "411001");
        detailsPayload.put("address", "FC Road, Shivajinagar");
        detailsPayload.put("area", "Shivajinagar");
        detailsPayload.put("latitude", new BigDecimal("18.5210"));
        detailsPayload.put("longitude", new BigDecimal("73.8550"));

        mockMvc.perform(put("/api/admin/leads/" + lead.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(detailsPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.customerName").value("Matching Call Updated"))
                .andExpect(jsonPath("$.data.district").value("PuneMatchTest"))
                .andExpect(jsonPath("$.data.status").value("WARM"))
                .andExpect(jsonPath("$.data.note").value("Initial Smart Matching Note"));

        // 2. Update status + work tracking + follow-up with blank note -> existing note preserved & WARM -> INTERESTED logged
        Map<String, Object> statusPayload = new HashMap<>();
        statusPayload.put("status", "INTERESTED");
        statusPayload.put("workArea", "2400");
        statusPayload.put("workDate", "7/2026");
        statusPayload.put("clearWorkDate", false);
        statusPayload.put("followUpDate", "25/12/2026");
        statusPayload.put("clearFollowUpDate", false);
        statusPayload.put("note", null);

        mockMvc.perform(put("/api/admin/leads/" + lead.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INTERESTED"))
                .andExpect(jsonPath("$.data.workArea").value("2400"))
                .andExpect(jsonPath("$.data.workDate").value("07/2026"))
                .andExpect(jsonPath("$.data.followUpDate").value("25/12/2026"))
                .andExpect(jsonPath("$.data.note").value("Initial Smart Matching Note"));

        // 3. History preserves true WARM -> INTERESTED transition
        mockMvc.perform(get("/api/admin/leads/" + lead.getId() + "/history")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].fromStatus").value("WARM"))
                .andExpect(jsonPath("$.data[0].toStatus").value("INTERESTED"));

        // 4. Matching results immediately reflect updated PuneMatchTest district
        mockMvc.perform(get("/api/admin/leads/" + lead.getId() + "/contractors")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(targetContractor.getId().intValue())));
    }
}
