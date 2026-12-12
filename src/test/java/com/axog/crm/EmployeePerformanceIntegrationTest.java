package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.entity.LeadStatusHistory;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.LeadStatusHistoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional(isolation = Isolation.REPEATABLE_READ)
public class EmployeePerformanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private LeadStatusHistoryRepository historyRepo;

    @Autowired
    private LeadAssignmentRepository assignmentRepo;

    @PersistenceContext
    private EntityManager em;

    private static final java.util.concurrent.atomic.AtomicInteger SEQ = new java.util.concurrent.atomic.AtomicInteger(100);

    private String uniqueMobile(String prefix) {
        long base = (System.currentTimeMillis() % 100000L) * 1000L + (SEQ.incrementAndGet() % 1000L);
        return prefix + String.format("%08d", base);
    }

    private Lead createLead(String username, String mobilePrefix) {
        Lead l = new Lead();
        l.setCustomerName("Perf Lead");
        l.setMobile(uniqueMobile(mobilePrefix));
        l.setAddress("Nagpur");
        l.setDistrict("Nagpur");
        l.setState("Maharashtra");
        l.setStatus(LeadStatus.HOT);
        l.setCreatedBy(username);
        return leadRepo.save(l);
    }

    private LeadStatusHistory createHistory(Lead lead, String username) {
        LeadStatusHistory h = new LeadStatusHistory();
        h.setLead(lead);
        h.setFromStatus(LeadStatus.HOT);
        h.setToStatus(LeadStatus.WARM);
        h.setChangedBy(username);
        return historyRepo.save(h);
    }

    private LeadAssignment createAssignment(Lead lead, Contractor c, String username) {
        LeadAssignment a = new LeadAssignment();
        a.setLead(lead);
        a.setContractor(c);
        a.setStatus(AssignmentStatus.SEND);
        a.setExpiresAt(LocalDateTime.now().plusHours(48));
        a.setAssignedBy(username);
        return assignmentRepo.save(a);
    }

    private void setTimestamp(String table, String col, Long id, LocalDateTime ts) {
        em.createNativeQuery("UPDATE " + table + " SET " + col + " = :ts WHERE id = :id")
                .setParameter("ts", Timestamp.valueOf(ts))
                .setParameter("id", id)
                .executeUpdate();
    }

    private JsonNode findByUsername(JsonNode array, String username) {
        for (JsonNode item : array) {
            if (username.equalsIgnoreCase(item.get("username").asText())) {
                return item;
            }
        }
        return null;
    }

    @Test
    @WithMockUser(username = "superadmin", roles = { "SUPER_ADMIN" })
    public void testThisWeekEndpointMatchesManualMondayToTodayRange() throws Exception {
        LocalDate todayIst = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        LocalDate mondayIst = todayIst.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        String username = "perf_week_test_" + System.nanoTime();
        Employee emp = new Employee();
        emp.setName("Perf Tester");
        emp.setUsername(username);
        emp.setPassword("secret123");
        emp.setMobile(uniqueMobile("91"));
        emp.setRole(Role.ADMIN);
        emp.setAssignedStates("Maharashtra");
        emp.setAssignedDistricts("Nagpur");
        emp.setIsActive(true);
        employeeRepo.saveAndFlush(emp);

        Contractor c = new Contractor();
        c.setContractorName("Perf Contractor");
        c.setMobile(uniqueMobile("92"));
        c.setAltMobile(uniqueMobile("93"));
        c.setDistrict("Nagpur");
        c.setState("Maharashtra");
        c.setPincode("440001");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(todayIst.minusDays(2));
        c.setSubscriptionExpiry(todayIst.plusDays(30));
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        contractorRepo.saveAndFlush(c);

        Lead leadBefore = createLead(username, "81");
        Lead leadStart = createLead(username, "82");
        Lead leadEnd = createLead(username, "83");
        Lead leadAfter = createLead(username, "84");

        LeadStatusHistory hBefore = createHistory(leadStart, username);
        LeadStatusHistory hInWeek = createHistory(leadStart, username);
        LeadStatusHistory hAfter = createHistory(leadStart, username);

        LeadAssignment aBefore = createAssignment(leadStart, c, username);
        LeadAssignment aInWeek = createAssignment(leadStart, c, username);
        LeadAssignment aAfter = createAssignment(leadStart, c, username);

        em.flush();

        setTimestamp("leads", "created_at", leadBefore.getId(), mondayIst.atStartOfDay().minusSeconds(1));
        setTimestamp("leads", "created_at", leadStart.getId(), mondayIst.atStartOfDay());
        setTimestamp("leads", "created_at", leadEnd.getId(), todayIst.atTime(23, 59, 59));
        setTimestamp("leads", "created_at", leadAfter.getId(), todayIst.plusDays(1).atStartOfDay());

        setTimestamp("lead_status_history", "changed_at", hBefore.getId(), mondayIst.atStartOfDay().minusSeconds(1));
        setTimestamp("lead_status_history", "changed_at", hInWeek.getId(), todayIst.atTime(12, 0));
        setTimestamp("lead_status_history", "changed_at", hAfter.getId(), todayIst.plusDays(1).atStartOfDay());

        setTimestamp("lead_assignments", "created_at", aBefore.getId(), mondayIst.atStartOfDay().minusSeconds(1));
        setTimestamp("lead_assignments", "created_at", aInWeek.getId(), mondayIst.atTime(0, 1));
        setTimestamp("lead_assignments", "created_at", aAfter.getId(), todayIst.plusDays(1).atStartOfDay());

        em.flush();
        em.clear();

        MvcResult weekResult = mockMvc.perform(get("/api/admin/employees/performance")
                        .param("range", "week"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        MvcResult customResult = mockMvc.perform(get("/api/admin/employees/performance")
                        .param("range", "custom")
                        .param("startDate", mondayIst.toString())
                        .param("endDate", todayIst.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        JsonNode weekData = objectMapper.readTree(weekResult.getResponse().getContentAsString()).get("data");
        JsonNode customData = objectMapper.readTree(customResult.getResponse().getContentAsString()).get("data");

        JsonNode weekEmp = findByUsername(weekData, username);
        JsonNode customEmp = findByUsername(customData, username);

        assertNotNull(weekEmp);
        assertEquals(customEmp, weekEmp);
        assertEquals(2L, weekEmp.get("leadsCreated").asLong());
        assertEquals(1L, weekEmp.get("statusUpdates").asLong());
        assertEquals(1L, weekEmp.get("leadsAssigned").asLong());
        assertEquals(4L, weekEmp.get("totalActions").asLong());
        assertEquals(customData, weekData);
    }
}
