package com.axog.crm;

import com.axog.crm.entity.Lead;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.repository.LeadRepository;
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
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class WorkTrackingRestructureTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LeadRepository leadRepo;

    @PersistenceContext
    private EntityManager em;

    private Lead createTrackedLead(String name, String suffix, LeadStatus status, String work, String workDate) {
        Lead l = new Lead();
        l.setCustomerName(name);
        l.setMobile("955511" + suffix);
        l.setDistrict("Nagpur");
        l.setState("Maharashtra");
        l.setAddress("10 Work Street");
        l.setConstructionWork(work);
        l.setWorkDate(workDate);
        l.setStatus(status);
        return leadRepo.saveAndFlush(l);
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Dismiss (X) is rejected for non-terminal stages and only allowed for CANCELLED, NOT_INTERESTED, WORK_STARTED")
    public void testDismissWorkTrackingRestrictedToTerminalStages() throws Exception {
        LeadStatus[] blockedStatuses = {
                LeadStatus.HOT,
                LeadStatus.WARM,
                LeadStatus.INTERESTED,
                LeadStatus.COLD,
                LeadStatus.PENDING,
                LeadStatus.POSTPONED,
                LeadStatus.SITE_FINAL
        };

        int idx = 0;
        for (LeadStatus st : blockedStatuses) {
            idx++;
            Lead lead = createTrackedLead("WT Blocked " + st.name(), String.format("01%02d", idx),
                    st, "Civil", "06/2026");

            Map<String, Object> req = new HashMap<>();
            req.put("status", st.name());
            req.put("clearWorkDate", true);

            mockMvc.perform(put("/api/admin/leads/" + lead.getId() + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());

            em.flush();
            em.clear();
            Lead unchanged = leadRepo.findById(lead.getId()).orElse(null);
            assertNotNull(unchanged);
            assertEquals("06/2026", unchanged.getWorkDate(),
                    "Work date must remain intact when dismiss is blocked for " + st);
        }

        LeadStatus[] allowedStatuses = {
                LeadStatus.CANCELLED,
                LeadStatus.NOT_INTERESTED,
                LeadStatus.WORK_STARTED
        };

        for (LeadStatus st : allowedStatuses) {
            idx++;
            Lead lead = createTrackedLead("WT Allowed " + st.name(), String.format("02%02d", idx),
                    st, "Civil", "06/2026");

            Map<String, Object> req = new HashMap<>();
            req.put("status", st.name());
            req.put("clearWorkDate", true);

            mockMvc.perform(put("/api/admin/leads/" + lead.getId() + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk());

            em.flush();
            em.clear();
            Lead cleared = leadRepo.findById(lead.getId()).orElse(null);
            assertNotNull(cleared);
            assertNull(cleared.getWorkDate(), "Work date should be cleared for " + st);
        }
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Updating work type and month on active lead updates record in new month without removing lead or altering status")
    public void testUpdatingWorkAndMonthPreservesLeadInWorkTracking() throws Exception {
        Lead lead = createTrackedLead("WT Reschedule Lead", "0301", LeadStatus.WARM, "Civil", "06/2026");
        em.flush();
        em.clear();

        Map<String, Object> editReq = new HashMap<>();
        editReq.put("constructionWork", "Interior & Renovation");
        editReq.put("workDate", "09/2026");

        mockMvc.perform(put("/api/admin/leads/" + lead.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(editReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.constructionWork").value("Interior & Renovation"))
                .andExpect(jsonPath("$.data.workDate").value("09/2026"))
                .andExpect(jsonPath("$.data.status").value("WARM"));

        em.flush();
        em.clear();

        // Lead moves cleanly to 09/2026 and stays active in Work Tracking
        mockMvc.perform(get("/api/admin/leads/work-tracking")
                        .param("date", "2026-09")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(lead.getId().intValue())))
                .andExpect(jsonPath("$.data[?(@.id==" + lead.getId() + ")].constructionWork",
                        hasItem("Interior & Renovation")));

        mockMvc.perform(get("/api/admin/leads/work-tracking")
                        .param("date", "2026-06")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", not(hasItem(lead.getId().intValue()))));
    }
}
