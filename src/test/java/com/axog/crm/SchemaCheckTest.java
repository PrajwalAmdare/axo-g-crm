package com.axog.crm;

import com.axog.crm.dto.request.LeadCreateRequest;
import com.axog.crm.dto.request.LeadStatusUpdateRequest;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.service.LeadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SchemaCheckTest {

    @Autowired
    private LeadService leadService;

    @Test
    @Transactional
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    public void testWorkDateNormalizationAndTracking() {
        System.out.println("=== INTEGRATION TEST START ===");

        // 1. Test creation with "June 2026"
        LeadCreateRequest req1 = new LeadCreateRequest();
        req1.setCustomerName("Test Normalization One");
        req1.setMobile("9900000001");
        req1.setAddress("Test Road 1");
        req1.setPincode("400001");
        req1.setDistrict("Nagpur");
        req1.setState("Maharashtra");
        req1.setConstructionWork("Civil");
        req1.setStatus(LeadStatus.HOT);
        req1.setWorkDate("June 2026");

        LeadResponse res1 = leadService.createLead(req1);
        System.out.println("Normalized 'June 2026' saved as: " + res1.getWorkDate());
        assertEquals("06/2026", res1.getWorkDate(), "June 2026 must be normalized to 06/2026");

        // 2. Test creation with "2026-05"
        LeadCreateRequest req2 = new LeadCreateRequest();
        req2.setCustomerName("Test Normalization Two");
        req2.setMobile("9900000002");
        req2.setAddress("Test Road 2");
        req2.setPincode("400002");
        req2.setDistrict("Nagpur");
        req2.setState("Maharashtra");
        req2.setConstructionWork("Civil");
        req2.setStatus(LeadStatus.HOT);
        req2.setWorkDate("2026-05");

        LeadResponse res2 = leadService.createLead(req2);
        System.out.println("Normalized '2026-05' saved as: " + res2.getWorkDate());
        assertEquals("05/2026", res2.getWorkDate(), "2026-05 must be normalized to 05/2026");

        // 3. Test status update and transition to WORK_STARTED
        LeadStatusUpdateRequest updateReq = new LeadStatusUpdateRequest();
        updateReq.setStatus(LeadStatus.WORK_STARTED);
        updateReq.setWorkDate("May 2026");
        updateReq.setNote("Starting construction work");

        LeadResponse res3 = leadService.updateStatus(res1.getId(), updateReq);
        System.out.println("Lead updated to WORK_STARTED with workDate 'May 2026' saved as: " + res3.getWorkDate());
        assertEquals(LeadStatus.WORK_STARTED, res3.getStatus());
        assertEquals("05/2026", res3.getWorkDate(), "May 2026 must be normalized to 05/2026 on status update");

        // 4. Verify retrieval in work-tracking
        List<LeadResponse> trackingLeads = leadService.getWorkTracking("all");
        System.out.println("Total work-tracking leads fetched: " + trackingLeads.size());
        
        boolean foundTestLead = false;
        for (LeadResponse tl : trackingLeads) {
            System.out.println("Tracked Lead: ID=" + tl.getId() + ", Name=" + tl.getCustomerName() + ", WorkDate=" + tl.getWorkDate() + ", Status=" + tl.getStatus());
            if (tl.getId().equals(res1.getId())) {
                foundTestLead = true;
                assertEquals("05/2026", tl.getWorkDate());
            }
        }
        
        assertTrue(foundTestLead, "The promoted test lead must be present in the work tracking list");
        System.out.println("=== INTEGRATION TEST SUCCESS ===");
    }
}
