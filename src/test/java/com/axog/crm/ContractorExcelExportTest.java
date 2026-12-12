package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.ExcelExportRequest;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.*;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.ExcelExportRequestRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ContractorExcelExportTest {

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

    @Autowired
    private ExcelExportRequestRepository exportReqRepo;

    @PersistenceContext
    private EntityManager em;

    private void unlockLatestRequestFor(String username) {
        ExcelExportRequest req = exportReqRepo.findByRequestedByUsernameOrderByRequestedAtDesc(
                        username, org.springframework.data.domain.PageRequest.of(0, 1))
                .getContent().get(0);
        req.setAvailableAt(LocalDateTime.now().minusMinutes(1));
        req.setExpiresAt(LocalDateTime.now().plusHours(23));
        exportReqRepo.saveAndFlush(req);
    }

    private Employee createAdmin(String username, String mobile, Role role, String districts, String states) {
        Employee e = new Employee();
        e.setName(username);
        e.setUsername(username);
        e.setPassword("secret");
        e.setMobile(mobile);
        e.setRole(role);
        e.setAssignedDistricts(districts);
        e.setAssignedStates(states);
        e.setIsActive(true);
        return employeeRepo.saveAndFlush(e);
    }

    private Contractor createContractor(String name, String suffix, String district, String serviceDistricts,
                                        String state, String work, ContractorStatus status) {
        Contractor c = new Contractor();
        c.setContractorName(name);
        c.setFirmName("Firm " + name);
        c.setMobile("933311" + suffix);
        c.setAltMobile("933322" + suffix);
        c.setDistrict(district);
        c.setServiceDistricts(serviceDistricts);
        c.setState(state);
        c.setPincode("440001");
        c.setWorkCategories(work);
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setPackageAmount(12000);
        c.setSubscriptionStart(LocalDate.now().minusDays(5));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(180));
        c.setStatus(status);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        return contractorRepo.saveAndFlush(c);
    }

    private void assignLead(Contractor c, String district, LeadStatus leadStatus, AssignmentStatus assignStatus, String suffix) {
        Lead l = new Lead();
        l.setCustomerName("Export Lead " + suffix);
        l.setMobile("933344" + suffix);
        l.setDistrict(district);
        l.setState("Maharashtra");
        l.setAddress("Road " + suffix);
        l.setConstructionWork("Civil");
        l.setStatus(leadStatus);
        l = leadRepo.saveAndFlush(l);

        LeadAssignment a = new LeadAssignment();
        a.setLead(l);
        a.setContractor(c);
        a.setStatus(assignStatus);
        a.setExpiresAt(LocalDateTime.now().plusHours(48));
        assignRepo.saveAndFlush(a);
    }

    @Test
    @DisplayName("GET /api/admin/contractors/export respects status, state, district, work, search filters and exports full unpaged .xlsx")
    public void testFilteredContractorExcelExportAndDistrictScoping() throws Exception {
        createAdmin("exp_super_admin", "9333000001", Role.SUPER_ADMIN, "ALL", "ALL");
        createAdmin("exp_pune_admin", "9333000002", Role.ADMIN, "Pune", "Maharashtra");

        Contractor nagpurMulti = createContractor("ExpMulti_Unique77", "0101", "Nagpur", "Nagpur,Pune",
                "Maharashtra", "Civil,Structural", ContractorStatus.ACTIVE);
        Contractor puneOnly = createContractor("ExpPune_Unique77", "0102", "Pune", "Pune",
                "Maharashtra", "Civil", ContractorStatus.ACTIVE);
        createContractor("ExpBlocked_Unique77", "0103", "Pune", "Pune",
                "Maharashtra", "Civil", ContractorStatus.BLOCKED);
        createContractor("ExpOtherWork_Unique77", "0104", "Pune", "Pune",
                "Maharashtra", "Interior", ContractorStatus.ACTIVE);

        // Assign 1 Nagpur lead + 1 Pune lead to multi-district contractor
        assignLead(nagpurMulti, "Nagpur", LeadStatus.HOT, AssignmentStatus.ACCEPTED, "0101");
        assignLead(nagpurMulti, "Pune", LeadStatus.WARM, AssignmentStatus.SEND, "0102");
        assignLead(puneOnly, "Pune", LeadStatus.HOT, AssignmentStatus.ACCEPTED, "0103");

        em.flush();
        em.clear();

        // 1. Filtered SUPER_ADMIN export (Unique77 + ACTIVE + Civil + Maharashtra -> locked for 30 min first, then unlocked .xlsx)
        mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "Unique77")
                        .param("status", "ACTIVE")
                        .param("state", "Maharashtra")
                        .param("work", "Civil")
                        .with(user("exp_super_admin").roles("SUPER_ADMIN")))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.unlocked").value(false))
                .andExpect(jsonPath("$.data.delayMinutes").value(30));

        unlockLatestRequestFor("exp_super_admin");

        MvcResult res = mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "Unique77")
                        .param("status", "ACTIVE")
                        .param("state", "Maharashtra")
                        .param("work", "Civil")
                        .with(user("exp_super_admin").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("spreadsheetml.sheet")))
                .andExpect(header().string("Content-Disposition", containsString("contractors_ACTIVE_")))
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(res.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractors");
            assertNotNull(sheet);
            assertEquals("ID", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("Contractor Name", sheet.getRow(0).getCell(2).getStringCellValue());
            assertEquals(3, sheet.getPhysicalNumberOfRows()); // Header + 2 matching contractors

            Set<String> names = new HashSet<>();
            for (int r = 1; r < sheet.getPhysicalNumberOfRows(); r++) {
                Row row = sheet.getRow(r);
                names.add(row.getCell(2).getStringCellValue());
                if ("ExpMulti_Unique77".equals(row.getCell(2).getStringCellValue())) {
                    assertEquals(2.0, row.getCell(29).getNumericCellValue()); // Assigned Leads = 2 globally
                    assertEquals(1.0, row.getCell(30).getNumericCellValue()); // Accepted Leads = 1 globally
                }
            }
            assertTrue(names.contains("ExpMulti_Unique77"));
            assertTrue(names.contains("ExpPune_Unique77"));
            assertFalse(names.contains("ExpBlocked_Unique77"));
            assertFalse(names.contains("ExpOtherWork_Unique77"));
        }

        // 2. Pune Admin export: locked first, then sees multi-district contractor with ONLY Pune-scoped assigned/warm counts (Assigned=1, Hot=0, Warm=1)
        mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "ExpMulti_Unique77")
                        .param("status", "ACTIVE")
                        .with(user("exp_pune_admin").roles("ADMIN")))
                .andExpect(status().isLocked());

        unlockLatestRequestFor("exp_pune_admin");

        MvcResult puneRes = mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "ExpMulti_Unique77")
                        .param("status", "ACTIVE")
                        .with(user("exp_pune_admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(puneRes.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractors");
            assertEquals(2, sheet.getPhysicalNumberOfRows());
            Row row = sheet.getRow(1);
            assertEquals("ExpMulti_Unique77", row.getCell(2).getStringCellValue());
            assertEquals(1.0, row.getCell(29).getNumericCellValue()); // Assigned Leads in Pune only = 1
            assertEquals(0.0, row.getCell(30).getNumericCellValue()); // Accepted in Pune only = 0
            assertEquals(0.0, row.getCell(31).getNumericCellValue()); // Hot in Pune = 0
            assertEquals(1.0, row.getCell(32).getNumericCellValue()); // Warm in Pune = 1
        }
    }

    @Test
    @DisplayName("GET /api/admin/contractors/export returns all matching rows (>20) across pages after 30-min unlock")
    public void testUnpagedExportReturnsAllMatchingRows() throws Exception {
        createAdmin("exp_super_bulk", "9333000003", Role.SUPER_ADMIN, "ALL", "ALL");

        for (int i = 1; i <= 23; i++) {
            createContractor("BulkExport88_" + i, String.format("05%02d", i), "Nagpur", "Nagpur",
                    "Maharashtra", "Civil", ContractorStatus.ACTIVE);
        }

        em.flush();
        em.clear();

        mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "BulkExport88_")
                        .param("status", "ACTIVE")
                        .with(user("exp_super_bulk").roles("SUPER_ADMIN")))
                .andExpect(status().isLocked());

        unlockLatestRequestFor("exp_super_bulk");

        MvcResult res = mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "BulkExport88_")
                        .param("status", "ACTIVE")
                        .with(user("exp_super_bulk").roles("SUPER_ADMIN")))
                .andExpect(status().isOk())
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(res.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractors");
            assertEquals(24, sheet.getPhysicalNumberOfRows()); // 1 header + 23 contractors (>20 page size!)
        }
    }
}
