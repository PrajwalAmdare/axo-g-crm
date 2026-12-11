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
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
public class AdminLeadStatusCountsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadAssignmentRepository assignRepo;

    @PersistenceContext
    private EntityManager em;

    private static final AtomicInteger SEQ = new AtomicInteger(100);

    private String uniquePhone(String prefix) {
        long base = (System.currentTimeMillis() % 100000L) * 1000L + (SEQ.incrementAndGet() % 1000L);
        return prefix + String.format("%08d", base);
    }

    private Employee createTestAdmin(String suffix, String state, String district) {
        Employee e = new Employee();
        e.setName("Test Admin " + suffix);
        e.setUsername("test_admin_" + suffix + "_" + System.nanoTime());
        e.setPassword("password123");
        e.setMobile(uniquePhone("98"));
        e.setRole(Role.ADMIN);
        e.setAssignedStates(state);
        e.setAssignedDistricts(district);
        e.setIsActive(true);
        return employeeRepo.saveAndFlush(e);
    }

    private Contractor createTestContractor(String suffix, String state, String district) {
        Contractor c = new Contractor();
        c.setContractorName("Test Contractor " + suffix);
        c.setMobile(uniquePhone("97"));
        c.setAltMobile(uniquePhone("95"));
        c.setDistrict(district);
        c.setState(state);
        c.setPincode("440001");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now().minusDays(2));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(180));
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        return contractorRepo.saveAndFlush(c);
    }

    private Lead createTestLead(LeadStatus status, String state, String district) {
        String phone = uniquePhone("96");
        Lead l = new Lead();
        l.setCustomerName("Customer " + status.name() + " " + phone);
        l.setMobile(phone);
        l.setAddress("Test Address");
        l.setState(state);
        l.setDistrict(district);
        l.setConstructionWork("Civil");
        l.setStatus(status);
        return leadRepo.saveAndFlush(l);
    }

    private LeadAssignment createAcceptedAssignment(Lead lead, Contractor contractor) {
        LeadAssignment la = new LeadAssignment();
        la.setLead(lead);
        la.setContractor(contractor);
        la.setStatus(AssignmentStatus.ACCEPTED);
        la.setPhoneRevealed(true);
        la.setExpiresAt(LocalDateTime.now().plusHours(24));
        return assignRepo.saveAndFlush(la);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchCounts(Long assignedTo) throws Exception {
        MockHttpServletRequestBuilder req = get("/api/admin/leads/counts").accept(MediaType.APPLICATION_JSON);
        if (assignedTo != null) {
            req = req.param("assignedTo", String.valueOf(assignedTo));
        }
        MvcResult res = mockMvc.perform(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        Map<String, Object> body = objectMapper.readValue(res.getResponse().getContentAsString(), Map.class);
        return (Map<String, Object>) body.get("data");
    }

    @SuppressWarnings("unchecked")
    private long fetchLeadTotalElements(Long assignedTo, String statusParam, String assignStatusParam) throws Exception {
        MockHttpServletRequestBuilder req = get("/api/admin/leads")
                .param("page", "0")
                .param("size", "20")
                .accept(MediaType.APPLICATION_JSON);
        if (assignedTo != null) {
            req = req.param("assignedTo", String.valueOf(assignedTo));
        }
        if (statusParam != null) {
            req = req.param("status", statusParam);
        }
        if (assignStatusParam != null) {
            req = req.param("assignStatus", assignStatusParam);
        }
        MvcResult res = mockMvc.perform(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        Map<String, Object> body = objectMapper.readValue(res.getResponse().getContentAsString(), Map.class);
        Map<String, Object> data = (Map<String, Object>) body.get("data");
        return ((Number) data.get("totalElements")).longValue();
    }

    private long num(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val == null ? 0L : ((Number) val).longValue();
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testDynamicLeadStatusCountsBySelectedAdmin() throws Exception {
        String state = "TestCountState";
        String distA = "TestCountDistA_" + System.nanoTime();
        String distB = "TestCountDistB_" + System.nanoTime();
        String distZero = "TestCountDistZero_" + System.nanoTime();

        Employee adminA = createTestAdmin("A", state, distA);
        Employee adminB = createTestAdmin("B", state, distB);
        Employee adminZero = createTestAdmin("Zero", state, distZero);

        Contractor c1 = createTestContractor("1", state, distA);
        Contractor c2 = createTestContractor("2", state, distA);
        Contractor c3 = createTestContractor("3", state, distB);

        // Baseline "All Admins" counts before inserting test leads
        Map<String, Object> baselineAll = fetchCounts(null);

        // Admin A leads (10 leads across all tabs, including 2 ACCEPTED assignments on one HOT lead to verify no duplicate counting)
        Lead aHotAssigned = createTestLead(LeadStatus.HOT, state, distA);
        createAcceptedAssignment(aHotAssigned, c1);
        createAcceptedAssignment(aHotAssigned, c2); // second ACCEPTED assignment on same lead must not double-count

        createTestLead(LeadStatus.HOT, state, distA);           // Unassigned
        createTestLead(LeadStatus.WARM, state, distA);          // Unassigned
        createTestLead(LeadStatus.INTERESTED, state, distA);    // Unassigned
        createTestLead(LeadStatus.COLD, state, distA);
        createTestLead(LeadStatus.COLD, state, distA);
        createTestLead(LeadStatus.NOT_INTERESTED, state, distA);
        createTestLead(LeadStatus.WORK_STARTED, state, distA);
        createTestLead(LeadStatus.CANCELLED, state, distA);
        Lead aSiteFinal = createTestLead(LeadStatus.SITE_FINAL, state, distA);
        createAcceptedAssignment(aSiteFinal, c1); // SITE_FINAL is excluded from Assigned count

        // Admin B leads (3 leads)
        Lead bWarmAssigned = createTestLead(LeadStatus.WARM, state, distB);
        createAcceptedAssignment(bWarmAssigned, c3);
        Lead bCold = createTestLead(LeadStatus.COLD, state, distB);
        createTestLead(LeadStatus.CANCELLED, state, distB);

        em.flush();
        em.clear();

        // 1. Verify "All Admins" counts include all newly added leads (baseline + 13)
        Map<String, Object> allCounts = fetchCounts(null);
        assertEquals(num(baselineAll, "all") + 13, num(allCounts, "all"));
        assertEquals(num(baselineAll, "ASSIGNED_TOTAL") + 2, num(allCounts, "ASSIGNED_TOTAL"));
        assertEquals(num(baselineAll, "UNASSIGNED") + 3, num(allCounts, "UNASSIGNED"));

        // 2. Verify Admin A counts match Admin A's leads ONLY
        Map<String, Object> countsA = fetchCounts(adminA.getId());
        assertEquals(10L, num(countsA, "all"));
        assertEquals(1L, num(countsA, "ASSIGNED_TOTAL"));
        assertEquals(3L, num(countsA, "UNASSIGNED"));
        assertEquals(2L, num(countsA, "COLD"));
        assertEquals(1L, num(countsA, "WARM"));
        assertEquals(2L, num(countsA, "HOT"));
        assertEquals(1L, num(countsA, "NOT_INTERESTED"));
        assertEquals(1L, num(countsA, "WORK_STARTED"));
        assertEquals(1L, num(countsA, "CANCELLED"));
        assertEquals(1L, num(countsA, "INTERESTED"));
        assertEquals(1L, num(countsA, "SITE_FINAL"));

        // 7. Verify Admin A's lead table totalElements matches every single tab count
        assertEquals(num(countsA, "all"), fetchLeadTotalElements(adminA.getId(), "", ""));
        assertEquals(num(countsA, "ASSIGNED_TOTAL"), fetchLeadTotalElements(adminA.getId(), "", "SENT"));
        assertEquals(num(countsA, "UNASSIGNED"), fetchLeadTotalElements(adminA.getId(), "UNASSIGNED", ""));
        for (String st : new String[]{"COLD", "WARM", "HOT", "NOT_INTERESTED", "WORK_STARTED", "CANCELLED", "INTERESTED", "SITE_FINAL"}) {
            assertEquals(num(countsA, st), fetchLeadTotalElements(adminA.getId(), st, ""), "Mismatch for status " + st);
        }

        // 3 & 4. Switch to Admin B and verify counts update to Admin B's leads ONLY
        Map<String, Object> countsB = fetchCounts(adminB.getId());
        assertEquals(3L, num(countsB, "all"));
        assertEquals(1L, num(countsB, "ASSIGNED_TOTAL"));
        assertEquals(0L, num(countsB, "UNASSIGNED"));
        assertEquals(1L, num(countsB, "COLD"));
        assertEquals(1L, num(countsB, "WARM"));
        assertEquals(0L, num(countsB, "HOT"));
        assertEquals(0L, num(countsB, "NOT_INTERESTED"));
        assertEquals(0L, num(countsB, "WORK_STARTED"));
        assertEquals(1L, num(countsB, "CANCELLED"));
        assertEquals(0L, num(countsB, "INTERESTED"));
        assertEquals(0L, num(countsB, "SITE_FINAL"));
        assertEquals(num(countsB, "all"), fetchLeadTotalElements(adminB.getId(), "", ""));
        assertEquals(num(countsB, "ASSIGNED_TOTAL"), fetchLeadTotalElements(adminB.getId(), "", "SENT"));
        assertEquals(num(countsB, "UNASSIGNED"), fetchLeadTotalElements(adminB.getId(), "UNASSIGNED", ""));

        // 8. Verify Admin with zero leads shows zero across all statuses
        Map<String, Object> countsZero = fetchCounts(adminZero.getId());
        assertEquals(0L, num(countsZero, "all"));
        assertEquals(0L, num(countsZero, "ASSIGNED_TOTAL"));
        assertEquals(0L, num(countsZero, "UNASSIGNED"));
        for (LeadStatus st : LeadStatus.values()) {
            assertEquals(0L, num(countsZero, st.name()));
        }
        assertEquals(0L, fetchLeadTotalElements(adminZero.getId(), "", ""));

        // 5. Switch back to All Admins (empty assignedTo) -> original overall counts restored
        MvcResult emptyParamRes = mockMvc.perform(get("/api/admin/leads/counts")
                        .param("assignedTo", "")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();
        Map<String, Object> emptyBody = objectMapper.readValue(emptyParamRes.getResponse().getContentAsString(), Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> restoredAll = (Map<String, Object>) emptyBody.get("data");
        assertEquals(num(allCounts, "all"), num(restoredAll, "all"));
        assertEquals(num(allCounts, "ASSIGNED_TOTAL"), num(restoredAll, "ASSIGNED_TOTAL"));
        assertEquals(num(allCounts, "UNASSIGNED"), num(restoredAll, "UNASSIGNED"));

        // 6. Change lead status (Admin B's COLD lead -> HOT) and verify Admin B counts update immediately
        Map<String, Object> statusReq = new HashMap<>();
        statusReq.put("status", "HOT");
        statusReq.put("note", "Escalated to HOT");

        mockMvc.perform(put("/api/admin/leads/" + bCold.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isOk());

        Map<String, Object> countsBAfterStatus = fetchCounts(adminB.getId());
        assertEquals(3L, num(countsBAfterStatus, "all"));
        assertEquals(0L, num(countsBAfterStatus, "COLD"));
        assertEquals(1L, num(countsBAfterStatus, "HOT"));
        assertEquals(1L, num(countsBAfterStatus, "UNASSIGNED"));
        assertEquals(1L, fetchLeadTotalElements(adminB.getId(), "HOT", ""));
        assertEquals(1L, fetchLeadTotalElements(adminB.getId(), "UNASSIGNED", ""));

        // 6b. Reassign/move lead from Admin B's district to Admin A's district and verify both admins' counts reflect it
        Lead refreshedBCold = leadRepo.findById(bCold.getId()).orElseThrow(AssertionError::new);
        refreshedBCold.setDistrict(distA);
        leadRepo.saveAndFlush(refreshedBCold);
        em.clear();

        Map<String, Object> countsAAfterMove = fetchCounts(adminA.getId());
        Map<String, Object> countsBAfterMove = fetchCounts(adminB.getId());
        assertEquals(11L, num(countsAAfterMove, "all"));
        assertEquals(3L, num(countsAAfterMove, "HOT"));
        assertEquals(4L, num(countsAAfterMove, "UNASSIGNED"));
        assertEquals(2L, num(countsBAfterMove, "all"));
        assertEquals(0L, num(countsBAfterMove, "HOT"));
        assertEquals(0L, num(countsBAfterMove, "UNASSIGNED"));
    }
}
