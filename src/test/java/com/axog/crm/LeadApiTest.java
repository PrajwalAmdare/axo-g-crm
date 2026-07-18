package com.axog.crm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class LeadApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;



    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testCreateAndEditLeadFollowUpDate() throws Exception {
        // 1. Create Lead
        Map<String, Object> createReq = new HashMap<>();
        createReq.put("customerName", "Test Customer");
        createReq.put("mobile", "9999988888");
        createReq.put("district", "Nagpur");
        createReq.put("state", "Maharashtra");
        createReq.put("followUpDate", "18/05/2026");
        createReq.put("status", "UNASSIGNED");
        createReq.put("address", "Test Address");
        createReq.put("pincode", "123456");
        createReq.put("constructionWork", "Test Work");

        MvcResult result = mockMvc.perform(post("/api/admin/leads")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.followUpDate").value("18/05/2026")) // Expecting it to be stored and returned as dd/MM/yyyy
                .andReturn();

        String responseStr = result.getResponse().getContentAsString();
        Map<String, Object> respMap = objectMapper.readValue(responseStr, Map.class);
        Map<String, Object> data = (Map<String, Object>) respMap.get("data");
        Integer id = (Integer) data.get("id");

        // 2. Update Follow-up Date
        Map<String, Object> updateReq = new HashMap<>();
        updateReq.put("status", "HOT");
        updateReq.put("followUpDate", "19/06/2026");
        updateReq.put("note", "Updating follow-up date");

        mockMvc.perform(put("/api/admin/leads/" + id + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReq)))
                .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.followUpDate").value("19/06/2026")); // Expecting updated date as dd/MM/yyyy
    }
}
