package com.axog.crm;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.ExcelExportRequest;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.ExcelExportRequestRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ContractorExportExcelTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private ExcelExportRequestRepository exportReqRepo;

    private static final AtomicInteger SEQ = new AtomicInteger(100);

    private void unlockLatestRequestFor(String username) {
        ExcelExportRequest req = exportReqRepo.findByRequestedByUsernameOrderByRequestedAtDesc(
                        username, org.springframework.data.domain.PageRequest.of(0, 1))
                .getContent().get(0);
        req.setAvailableAt(java.time.LocalDateTime.now().minusMinutes(1));
        req.setExpiresAt(java.time.LocalDateTime.now().plusHours(23));
        exportReqRepo.saveAndFlush(req);
    }

    private String uniquePhone(String prefix) {
        long base = (System.currentTimeMillis() % 100000L) * 1000L + (SEQ.incrementAndGet() % 1000L);
        return prefix + String.format("%08d", base);
    }

    private Contractor createContractor(String name, String firm, String state, String district,
            String workCategories, ContractorStatus status) {
        return createContractor(name, firm, state, district, workCategories, status, null);
    }

    private Contractor createContractor(String name, String firm, String state, String district,
            String workCategories, ContractorStatus status, String email) {
        Contractor c = new Contractor();
        c.setContractorName(name);
        c.setFirmName(firm);
        c.setMobile(uniquePhone("98"));
        c.setAltMobile(uniquePhone("97"));
        c.setEmail(email);
        c.setState(state);
        c.setDistrict(district);
        c.setPincode("390019");
        c.setWorkCategories(workCategories);
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now().minusDays(2));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(90));
        c.setStatus(status);
        c.setRegistrationStatus(status == ContractorStatus.PENDING_APPROVAL
                ? RegistrationStatus.PENDING
                : RegistrationStatus.APPROVED);
        return contractorRepo.saveAndFlush(c);
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testFilteredContractorExcelExport() throws Exception {
        String tag = "ExpTag" + System.nanoTime();
        String stateA = "TestStateA_" + tag;
        String stateB = "TestStateB_" + tag;

        createContractor("Bhavesh " + tag, "Maruti Firm", stateA, "Botad", "Civil", ContractorStatus.PENDING_APPROVAL);
        createContractor("Bharvad " + tag, "VG Firm", stateA, "Vadodara", "Civil,Interior", ContractorStatus.PENDING_APPROVAL);
        createContractor("Ramesh " + tag, "Ramesh Firm", stateA, "Botad", "Civil", ContractorStatus.ACTIVE);
        createContractor("Bhavesh Other " + tag, "Other Firm", stateB, "Surat", "Structural", ContractorStatus.PENDING_APPROVAL);

        // 1. Filter by search + status + stateName -> locked for 30 min first, then downloads exact 2 pending rows in stateA
        mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", tag)
                        .param("stateName", stateA)
                        .param("status", "PENDING_APPROVAL"))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.unlocked").value(false));

        unlockLatestRequestFor("superadmin");

        MvcResult res = mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", tag)
                        .param("stateName", stateA)
                        .param("status", "PENDING_APPROVAL"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".xlsx")))
                .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andReturn();

        byte[] bytes = res.getResponse().getContentAsByteArray();
        assertTrue(bytes.length > 0);

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = wb.getSheet("Contractors");
            assertNotNull(sheet);
            assertEquals("ID", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("Contractor Name", sheet.getRow(0).getCell(2).getStringCellValue());
            assertEquals(2, sheet.getLastRowNum()); // header + 2 rows

            List<String> names = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                names.add(row.getCell(2).getStringCellValue());
                assertEquals(stateA, row.getCell(7).getStringCellValue());
                assertEquals("PENDING_APPROVAL", row.getCell(27).getStringCellValue());
            }
            assertTrue(names.contains("Bhavesh " + tag));
            assertTrue(names.contains("Bharvad " + tag));
        }

        // 2. Filter by district + work -> locked first, then exports 2 rows after 30-min unlock
        mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", tag)
                        .param("district", "Botad")
                        .param("work", "Civil"))
                .andExpect(status().isLocked());

        unlockLatestRequestFor("superadmin");

        MvcResult resDist = mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", tag)
                        .param("district", "Botad")
                        .param("work", "Civil"))
                .andExpect(status().isOk())
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(resDist.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractors");
            assertEquals(2, sheet.getLastRowNum());
        }

        // 3. No matches -> 400 with descriptive message
        mockMvc.perform(get("/api/admin/contractors/export")
                        .param("search", "NoSuchContractor_" + System.nanoTime()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testContractorEmailListExport() throws Exception {
        String tag = "EmailTag" + System.nanoTime();
        String stateA = "EmailStateA_" + tag;
        String stateB = "EmailStateB_" + tag;

        createContractor("Alice " + tag, "Alice Firm", stateA, "Nagpur", "Civil", ContractorStatus.ACTIVE, "alice@example.com");
        createContractor("Bob " + tag, "Bob Firm", stateA, "Pune", "Interior", ContractorStatus.PENDING_APPROVAL, "  Bob@Example.com  ");
        createContractor("DupAlice " + tag, "Dup Firm", stateB, "Surat", "Civil", ContractorStatus.BLOCKED, "ALICE@EXAMPLE.COM");
        createContractor("NoEmail " + tag, "Null Firm", stateA, "Nagpur", "Civil", ContractorStatus.ACTIVE, null);
        createContractor("BlankEmail " + tag, "Blank Firm", stateA, "Nagpur", "Civil", ContractorStatus.ACTIVE, "   ");

        // 1. Default email export (uniqueOnly=true): locked for 30 min first with EMAILS variant, then downloads 2 unique emails
        mockMvc.perform(get("/api/admin/contractors/export/emails")
                        .param("search", tag))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.unlocked").value(false))
                .andExpect(jsonPath("$.data.exportVariant").value("EMAILS"))
                .andExpect(jsonPath("$.data.delayMinutes").value(30));

        unlockLatestRequestFor("superadmin");

        MvcResult uniqueRes = mockMvc.perform(get("/api/admin/contractors/export/emails")
                        .param("search", tag))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("Contractor_Emails_")))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".xlsx")))
                .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(uniqueRes.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractor Emails");
            assertNotNull(sheet);
            assertEquals("Sr. No.", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("Email ID", sheet.getRow(0).getCell(1).getStringCellValue());
            assertEquals("Contractor Name", sheet.getRow(0).getCell(2).getStringCellValue());
            assertEquals(2, sheet.getLastRowNum()); // 2 unique emails

            List<String> emailsLower = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                assertEquals((double) r, row.getCell(0).getNumericCellValue());
                String emailVal = row.getCell(1).getStringCellValue();
                assertFalse(emailVal.trim().isEmpty());
                assertEquals(emailVal.trim(), emailVal);
                emailsLower.add(emailVal.toLowerCase());
            }
            assertTrue(emailsLower.contains("alice@example.com"));
            assertTrue(emailsLower.contains("bob@example.com"));
        }

        // 2. uniqueOnly=false keeps duplicate email rows (locked first, then unlocked)
        mockMvc.perform(get("/api/admin/contractors/export/emails")
                        .param("search", tag)
                        .param("uniqueOnly", "false"))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.data.exportVariant").value("EMAILS"));

        unlockLatestRequestFor("superadmin");

        MvcResult allRes = mockMvc.perform(get("/api/admin/contractors/export/emails")
                        .param("search", tag)
                        .param("uniqueOnly", "false"))
                .andExpect(status().isOk())
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(allRes.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractor Emails");
            assertEquals(3, sheet.getLastRowNum());
        }

        // 3. Filtered email export by state + status via /export-emails alias (locked first, then unlocked)
        mockMvc.perform(get("/api/admin/contractors/export-emails")
                        .param("search", tag)
                        .param("stateName", stateA)
                        .param("status", "ACTIVE"))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.data.exportVariant").value("EMAILS"));

        unlockLatestRequestFor("superadmin");

        MvcResult filteredRes = mockMvc.perform(get("/api/admin/contractors/export-emails")
                        .param("search", tag)
                        .param("stateName", stateA)
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andReturn();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(filteredRes.getResponse().getContentAsByteArray()))) {
            Sheet sheet = wb.getSheet("Contractor Emails");
            assertEquals(1, sheet.getLastRowNum());
            assertEquals("alice@example.com", sheet.getRow(1).getCell(1).getStringCellValue());
            assertEquals("ACTIVE", sheet.getRow(1).getCell(7).getStringCellValue());
        }

        // 4. Only blank emails matching -> 400 Bad Request
        String noEmailTag = "OnlyBlank_" + System.nanoTime();
        createContractor("OnlyBlank " + noEmailTag, "Blank Firm", stateA, "Nagpur", "Civil", ContractorStatus.ACTIVE, "   ");
        mockMvc.perform(get("/api/admin/contractors/export/emails")
                        .param("search", noEmailTag))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
