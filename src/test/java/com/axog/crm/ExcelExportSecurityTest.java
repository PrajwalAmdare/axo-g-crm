package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.ExcelExportRequest;
import com.axog.crm.entity.ExcelSecurityAlert;
import com.axog.crm.entity.Lead;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.AuditLogRepository;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.ExcelExportRequestRepository;
import com.axog.crm.repository.ExcelSecurityAlertRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.SettingsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ExcelExportSecurityTest {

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
    private ExcelExportRequestRepository exportReqRepo;

    @Autowired
    private ExcelSecurityAlertRepository alertRepo;

    @Autowired
    private AuditLogRepository auditLogRepo;

    @Autowired
    private SettingsService settingsService;

    @PersistenceContext
    private EntityManager em;

    private static final AtomicInteger SEQ = new AtomicInteger(200);

    private String nextSuffix4() {
        int v = ((int) (System.nanoTime() % 90L) + 10) * 100 + (SEQ.incrementAndGet() % 100);
        return String.format("%04d", Math.abs(v) % 10000);
    }

    private Employee createEmployee(String username, String mobile, Role role, String districts, String states) {
        Employee e = new Employee();
        e.setName("Test " + username);
        e.setUsername(username);
        e.setPassword("secret123");
        e.setMobile(mobile);
        e.setRole(role);
        e.setAssignedDistricts(districts);
        e.setAssignedStates(states);
        e.setIsActive(true);
        return employeeRepo.saveAndFlush(e);
    }

    private Contractor createContractor(String tag, String mobileSuffix, String district) {
        Contractor c = new Contractor();
        c.setContractorName("SecContractor_" + tag);
        c.setFirmName("Firm_" + tag);
        c.setMobile("955500" + mobileSuffix);
        c.setAltMobile("955501" + mobileSuffix);
        c.setDistrict(district);
        c.setServiceDistricts(district);
        c.setState("Maharashtra");
        c.setPincode("440001");
        c.setWorkCategories("Civil");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now().minusDays(2));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(120));
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        return contractorRepo.saveAndFlush(c);
    }

    private Lead createLead(String tag, String mobileSuffix, String district) {
        Lead l = new Lead();
        l.setCustomerName("SecLead_" + tag);
        l.setMobile("955511" + mobileSuffix);
        l.setDistrict(district);
        l.setState("Maharashtra");
        l.setAddress("Main Road " + tag);
        l.setConstructionWork("Civil");
        l.setStatus(LeadStatus.HOT);
        return leadRepo.saveAndFlush(l);
    }

    @Test
    @DisplayName("Excel exports lock for 30 minutes even for Superadmin, send non-deletable reminders, and unlock after 30 minutes")
    public void test30MinLockAndNonDeletableSuperadminReminder() throws Exception {
        String tag = nextSuffix4();
        createEmployee("sec_super_" + tag, "955520" + tag, Role.SUPER_ADMIN, "ALL", "ALL");
        createContractor("C_" + tag, tag, "Nagpur");

        // 1. Request Contractor Excel export as SUPER_ADMIN
        String payload = "{\"exportType\":\"CONTRACTORS\",\"exportVariant\":\"DEFAULT\",\"filters\":{\"search\":\"SecContractor_C_" + tag + "\"}}";
        MvcResult reqRes = mockMvc.perform(post("/api/admin/excel-exports/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload)
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.effectiveStatus").value("LOCKED"))
                .andExpect(jsonPath("$.data.unlocked").value(false))
                .andExpect(jsonPath("$.data.delayMinutes").value(30))
                .andReturn();

        JsonNode reqNode = objectMapper.readTree(reqRes.getResponse().getContentAsString()).get("data");
        long reqId = reqNode.get("id").asLong();
        assertTrue(reqNode.get("remainingSeconds").asLong() >= 1790L);

        // 2. Attempting immediate download returns 423 Locked
        mockMvc.perform(get("/api/admin/excel-exports/" + reqId + "/download")
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.success").value(false));

        // 3. Direct /api/admin/contractors/export endpoint is also locked (cannot bypass timer)
        mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "SecContractor_C_" + tag)
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isLocked());

        // 4. Verify permanent reminder message was created for Superadmin and AuditLog recorded
        List<ExcelSecurityAlert> alerts = alertRepo.findByExportRequestIdOrderByCreatedAtDesc(reqId);
        assertEquals(1, alerts.size());
        ExcelSecurityAlert alert = alerts.get(0);
        assertEquals("DOWNLOAD_REQUESTED", alert.getAlertType());
        assertFalse(Boolean.TRUE.equals(alert.getAcknowledged()));
        assertTrue(alert.getMessage().contains("sec_super_" + tag));

        assertTrue(auditLogRepo.findAll().stream()
                .anyMatch(a -> "EXCEL_EXPORT_REQUESTED".equals(a.getAction()) && Long.valueOf(reqId).equals(a.getEntityId())));

        // 5. Verify NO delete endpoint exists and acknowledge only sets acknowledged=true without deleting
        int delAlertStatus = mockMvc.perform(delete("/api/admin/excel-exports/alerts/" + alert.getId())
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andReturn().getResponse().getStatus();
        assertTrue(delAlertStatus == 404 || delAlertStatus == 405, "Expected 404 or 405, got " + delAlertStatus);

        int delReqStatus = mockMvc.perform(delete("/api/admin/excel-exports/" + reqId)
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andReturn().getResponse().getStatus();
        assertTrue(delReqStatus == 404 || delReqStatus == 405, "Expected 404 or 405, got " + delReqStatus);

        long countBeforeAck = alertRepo.count();
        mockMvc.perform(post("/api/admin/excel-exports/alerts/" + alert.getId() + "/acknowledge")
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.acknowledged").value(true));
        assertEquals(countBeforeAck, alertRepo.count());

        // JPA entity listener also blocks deletion in Java
        RuntimeException deleteEx = assertThrows(RuntimeException.class, () -> {
            em.remove(alertRepo.getById(alert.getId()));
            em.flush();
        });
        assertTrue(containsMessage(deleteEx, "cannot be deleted"));
        em.clear();

        // 6. Simulate 30+ minutes elapsed -> download now succeeds with valid .xlsx workbook
        ExcelExportRequest dbReq = exportReqRepo.findById(reqId).orElseThrow(AssertionError::new);
        dbReq.setRequestedAt(LocalDateTime.now().minusMinutes(31));
        dbReq.setAvailableAt(LocalDateTime.now().minusMinutes(1));
        exportReqRepo.saveAndFlush(dbReq);

        MvcResult dlRes = mockMvc.perform(get("/api/admin/excel-exports/" + reqId + "/download")
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("spreadsheetml.sheet")))
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(dlRes.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractors");
            assertNotNull(sheet);
            assertEquals(2, sheet.getPhysicalNumberOfRows());
            assertEquals("SecContractor_C_" + tag, sheet.getRow(1).getCell(2).getStringCellValue());
        }

        // 7. Re-requesting after completion starts a fresh 30-min lock (cannot reuse old completed ticket)
        MvcResult secondReq = mockMvc.perform(post("/api/admin/excel-exports/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload)
                        .with(user("sec_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.effectiveStatus").value("LOCKED"))
                .andExpect(jsonPath("$.data.unlocked").value(false))
                .andReturn();
        long secondReqId = objectMapper.readTree(secondReq.getResponse().getContentAsString()).get("data").get("id").asLong();
        assertNotEquals(reqId, secondReqId);
    }

    @Test
    @DisplayName("Leads Excel export supports imp & full sheets with 30-min lock, caps list size, and Superadmin can block pending exports")
    public void testLeadsExportSecurityBlockAndRoleEnforcement() throws Exception {
        String tag = nextSuffix4();
        String cTag = nextSuffix4();
        createEmployee("lead_super_" + tag, "955530" + tag, Role.SUPER_ADMIN, "ALL", "ALL");
        createEmployee("lead_dist_admin_" + tag, "955531" + tag, Role.ADMIN, "Nagpur", "Maharashtra");
        createLead("L_" + tag, tag, "Nagpur");
        createContractor("DC_" + cTag, cTag, "Nagpur");

        // 1. District ADMIN cannot export LEADS Excel
        String leadFullPayload = "{\"exportType\":\"LEADS\",\"exportVariant\":\"all\",\"filters\":{\"search\":\"SecLead_L_" + tag + "\"}}";
        mockMvc.perform(post("/api/admin/excel-exports/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadFullPayload)
                        .with(user("lead_dist_admin_" + tag).roles("ADMIN")))
                .andExpect(status().isForbidden());

        // 2. Superadmin Leads Basic ("imp") request -> locked 30 mins -> unlocks into 10-column workbook
        String leadImpPayload = "{\"exportType\":\"LEADS\",\"exportVariant\":\"imp\",\"filters\":{\"search\":\"SecLead_L_" + tag + "\"}}";
        MvcResult impRes = mockMvc.perform(post("/api/admin/excel-exports/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadImpPayload)
                        .with(user("lead_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.effectiveStatus").value("LOCKED"))
                .andReturn();
        long impId = objectMapper.readTree(impRes.getResponse().getContentAsString()).get("data").get("id").asLong();

        ExcelExportRequest impReq = exportReqRepo.findById(impId).orElseThrow(AssertionError::new);
        impReq.setAvailableAt(LocalDateTime.now().minusSeconds(10));
        exportReqRepo.saveAndFlush(impReq);

        MvcResult dlImp = mockMvc.perform(get("/api/admin/excel-exports/" + impId + "/download")
                        .with(user("lead_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(dlImp.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Leads");
            assertNotNull(sheet);
            assertEquals(10, sheet.getRow(0).getPhysicalNumberOfCells());
            assertEquals("Lead ID", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("SecLead_L_" + tag, sheet.getRow(1).getCell(2).getStringCellValue());
        }

        // 2b. Superadmin Leads Full ("all") request -> 21-column workbook after 30-min unlock
        MvcResult fullRes = mockMvc.perform(post("/api/admin/excel-exports/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadFullPayload)
                        .with(user("lead_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.effectiveStatus").value("LOCKED"))
                .andReturn();
        long fullId = objectMapper.readTree(fullRes.getResponse().getContentAsString()).get("data").get("id").asLong();

        ExcelExportRequest fullReq = exportReqRepo.findById(fullId).orElseThrow(AssertionError::new);
        fullReq.setAvailableAt(LocalDateTime.now().minusSeconds(10));
        exportReqRepo.saveAndFlush(fullReq);

        MvcResult dlFull = mockMvc.perform(get("/api/admin/excel-exports/" + fullId + "/download")
                        .with(user("lead_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(dlFull.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Leads");
            assertNotNull(sheet);
            assertEquals(21, sheet.getRow(0).getPhysicalNumberOfCells());
            assertEquals("Full Address", sheet.getRow(0).getCell(9).getStringCellValue());
            assertEquals("SecLead_L_" + tag, sheet.getRow(1).getCell(2).getStringCellValue());
        }

        // 3. District Admin requests Contractors Excel -> Superadmin gets reminder -> Superadmin blocks it before 30 min
        String distContractorPayload = "{\"exportType\":\"CONTRACTORS\",\"exportVariant\":\"DEFAULT\",\"filters\":{\"district\":\"Nagpur\"}}";
        MvcResult distReqRes = mockMvc.perform(post("/api/admin/excel-exports/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distContractorPayload)
                        .with(user("lead_dist_admin_" + tag).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.effectiveStatus").value("LOCKED"))
                .andReturn();
        long distReqId = objectMapper.readTree(distReqRes.getResponse().getContentAsString()).get("data").get("id").asLong();

        // District Admin cannot read Superadmin alerts or reject requests
        mockMvc.perform(get("/api/admin/excel-exports/alerts")
                        .with(user("lead_dist_admin_" + tag).roles("ADMIN")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/excel-exports/" + distReqId + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Not authorized today\"}")
                        .with(user("lead_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.effectiveStatus").value("REJECTED"));

        // Even after advancing time past 30 mins, rejected request stays blocked (403)
        ExcelExportRequest rejectedReq = exportReqRepo.findById(distReqId).orElseThrow(AssertionError::new);
        rejectedReq.setAvailableAt(LocalDateTime.now().minusMinutes(5));
        exportReqRepo.saveAndFlush(rejectedReq);

        mockMvc.perform(get("/api/admin/excel-exports/" + distReqId + "/download")
                        .with(user("lead_dist_admin_" + tag).roles("ADMIN")))
                .andExpect(status().isForbidden());

        // 4. Bulk size=100000 on /api/admin/leads is capped to 200 & delay minutes cannot be reduced below 30
        mockMvc.perform(get("/api/admin/leads")
                        .param("page", "0")
                        .param("size", "100000")
                        .with(user("lead_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.size").value(200));

        mockMvc.perform(post("/api/settings/system")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"excel_download_delay_minutes\":\"1\"}")
                        .with(user("lead_super_" + tag).roles("SUPER_ADMIN")))
                .andExpect(status().isOk());
        assertEquals(30, settingsService.getExcelDownloadDelayMinutes());

        mockMvc.perform(post("/api/settings/system")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"excel_download_delay_minutes\":\"60\"}")
                        .with(user("lead_dist_admin_" + tag).roles("ADMIN")))
                .andExpect(status().isForbidden());

        assertTrue(exportReqRepo.findByRequestedByUsernameOrderByRequestedAtDesc("lead_dist_admin_" + tag, PageRequest.of(0, 5))
                .getContent().stream().anyMatch(r -> Long.valueOf(distReqId).equals(r.getId())));
    }

    private static boolean containsMessage(Throwable t, String needle) {
        Throwable cur = t;
        while (cur != null) {
            if (cur.getMessage() != null && cur.getMessage().toLowerCase().contains(needle.toLowerCase())) {
                return true;
            }
            cur = cur.getCause();
        }
        return false;
    }
}
