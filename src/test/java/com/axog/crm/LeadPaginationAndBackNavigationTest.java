package com.axog.crm;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class LeadPaginationAndBackNavigationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Static JS/CSS assets include renderSmartPagination, LeadNav, and Smart Back styling")
    public void testStaticAssetsContainPaginationAndSmartBack() throws Exception {
        mockMvc.perform(get("/static/js/admin.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("renderSmartPagination")))
                .andExpect(content().string(containsString("LeadNav")))
                .andExpect(content().string(containsString("pg-jump-input")));

        mockMvc.perform(get("/static/css/admin.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".pg-jump-input")))
                .andExpect(content().string(containsString(".btn-smart-back")));
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Lead pages resolve to expected views and API pagination works across All/Hot/Warm/Interested")
    public void testLeadViewsAndStatusPaginationApis() throws Exception {
        mockMvc.perform(get("/admin/leads"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/leads/list"));

        mockMvc.perform(get("/admin/leads/matching"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/leads/matching"));

        mockMvc.perform(get("/admin/leads/follow-ups"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/leads/follow-ups"));

        mockMvc.perform(get("/admin/leads/work-tracking"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/leads/work-tracking"));

        mockMvc.perform(get("/admin/leads/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/leads/detail"));

        mockMvc.perform(get("/admin/contractors"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/contractors/list"));

        for (String statusParam : new String[]{"", "HOT", "WARM", "INTERESTED"}) {
            mockMvc.perform(get("/api/admin/leads")
                            .param("page", "0")
                            .param("size", "20")
                            .param("status", statusParam)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.number").value(0))
                    .andExpect(jsonPath("$.data.totalPages").isNumber())
                    .andExpect(jsonPath("$.data.totalElements").isNumber());
        }

        mockMvc.perform(get("/api/admin/contractors")
                        .param("page", "0")
                        .param("size", "20")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.number").value(0))
                .andExpect(jsonPath("$.data.totalPages").isNumber())
                .andExpect(jsonPath("$.data.totalElements").isNumber());
    }
}
