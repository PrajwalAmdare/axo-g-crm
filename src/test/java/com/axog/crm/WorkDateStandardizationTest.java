package com.axog.crm;

import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.LeadStatusUpdateRequest;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.entity.Lead;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.LeadService;
import com.axog.crm.util.WorkDateNormalizer;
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
import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class WorkDateStandardizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LeadService leadService;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("WorkDateNormalizer standardizes 2-digit year variants (05/24, 5/24, May 24) to MM/YYYY")
    public void testWorkDateNormalizerUnitCases() {
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("05/24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("5/24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("05-24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("5.24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("May 24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("15/05/24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("05\\24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("5,24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("0524"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("052024"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("52024"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("May '24"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("15-May-2024"));
        assertEquals("05/2024", WorkDateNormalizer.normalizeForWrite("\u00A005 / 24\u200B"));
        assertEquals("05/2026", WorkDateNormalizer.normalizeForWrite("2026-05"));
        assertEquals("06/2026", WorkDateNormalizer.normalizeForWrite("June 2026"));
        assertEquals("09/2025", WorkDateNormalizer.normalizeForWrite("Sept-2025"));
        assertNull(WorkDateNormalizer.normalizeForWrite("   "));

        assertThrows(BadRequestException.class, () -> WorkDateNormalizer.normalizeForWrite("13/2024"));
        assertThrows(BadRequestException.class, () -> WorkDateNormalizer.normalizeForWrite("00/24"));
        assertThrows(BadRequestException.class, () -> WorkDateNormalizer.normalizeForWrite("2024"));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Lead creation, status update, and Work Tracking handle short/legacy work dates without errors")
    public void testLeadWorkDateCreationAndLegacyWorkTracking() throws Exception {
        // 1. Create with short "05/24" and "5/24"
        LeadCreateRequest req1 = new LeadCreateRequest();
        req1.setCustomerName("Short Date Customer 1");
        req1.setMobile("9444000101");
        req1.setAddress("Road 1");
        req1.setPincode("411042");
        req1.setDistrict("Nagpur");
        req1.setState("Maharashtra");
        req1.setConstructionWork("Civil");
        req1.setStatus(LeadStatus.HOT);
        req1.setWorkDate("05/24");

        LeadResponse r1 = leadService.createLead(req1);
        assertEquals("05/2024", r1.getWorkDate());

        // 2. Status update with "5/24" -> normalized to "05/2024"
        LeadStatusUpdateRequest upReq = new LeadStatusUpdateRequest();
        upReq.setStatus(LeadStatus.WARM);
        upReq.setWorkDate("5/24");
        LeadResponse updated = leadService.updateStatus(r1.getId(), upReq);
        assertEquals("05/2024", updated.getWorkDate());

        // 3. Simulate legacy already-stored bad rows in DB ("05/24" & "5/24")
        Lead legacyShort = new Lead();
        legacyShort.setCustomerName("Legacy Short 5/24");
        legacyShort.setMobile("9444000102");
        legacyShort.setAddress("Road 2");
        legacyShort.setPincode("411042");
        legacyShort.setDistrict("Nagpur");
        legacyShort.setState("Maharashtra");
        legacyShort.setConstructionWork("Civil");
        legacyShort.setStatus(LeadStatus.HOT);
        legacyShort.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        legacyShort.setWorkDate("5/24");
        legacyShort.setCreatedBy("superadmin");
        legacyShort = leadRepo.save(legacyShort);

        Lead legacyZeroShort = new Lead();
        legacyZeroShort.setCustomerName("Legacy Zero 05/24");
        legacyZeroShort.setMobile("9444000103");
        legacyZeroShort.setAddress("Road 3");
        legacyZeroShort.setPincode("411042");
        legacyZeroShort.setDistrict("Nagpur");
        legacyZeroShort.setState("Maharashtra");
        legacyZeroShort.setConstructionWork("Civil");
        legacyZeroShort.setStatus(LeadStatus.HOT);
        legacyZeroShort.setAssignmentStatus(AssignmentStatus.UNASSIGNED);
        legacyZeroShort.setWorkDate("05/24");
        legacyZeroShort.setCreatedBy("superadmin");
        legacyZeroShort = leadRepo.save(legacyZeroShort);

        em.flush();
        em.clear();

        // Month filter 2024-05 must return r1, legacyShort, and legacyZeroShort all formatted as 05/2024
        List<LeadResponse> may2024 = leadService.getWorkTracking("2024-05");
        assertTrue(may2024.stream().anyMatch(l -> l.getId().equals(r1.getId()) && "05/2024".equals(l.getWorkDate())));
        assertTrue(may2024.stream().anyMatch(l -> l.getCustomerName().equals("Legacy Short 5/24") && "05/2024".equals(l.getWorkDate())));
        assertTrue(may2024.stream().anyMatch(l -> l.getCustomerName().equals("Legacy Zero 05/24") && "05/2024".equals(l.getWorkDate())));

        // REST endpoint checks for 2024-05, short 05/24 / 5/24 params, and Old Customer Inquiry
        mockMvc.perform(get("/api/admin/leads/work-tracking").param("date", "2024-05").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].workDate", hasItem("05/2024")));

        mockMvc.perform(get("/api/admin/leads/work-tracking").param("date", "05/24").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].workDate", hasItem("05/2024")));

        mockMvc.perform(get("/api/admin/leads/work-tracking").param("date", "5/24").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].workDate", hasItem("05/2024")));

        mockMvc.perform(get("/api/admin/leads/work-tracking").param("date", "old").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.customerName=='Legacy Short 5/24')].workDate", hasItem("05/2024")));
    }
}
