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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class MultiDistrictContractorVisibilityTest {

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

    @PersistenceContext
    private EntityManager em;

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

    private Contractor createMultiDistrictContractor(String primaryDistrict, String serviceDistricts) {
        Contractor c = new Contractor();
        c.setContractorName("MultiDistrict Builder 77");
        c.setFirmName("MD Builders");
        c.setMobile("9111220001");
        c.setAltMobile("9111220002");
        c.setDistrict(primaryDistrict);
        c.setServiceDistricts(serviceDistricts);
        c.setState("Maharashtra");
        c.setPincode("440001");
        c.setWorkCategories("Painting,Civil");
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setSubscriptionStart(LocalDate.now().minusDays(2));
        c.setSubscriptionExpiry(LocalDate.now().plusDays(180));
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        return contractorRepo.saveAndFlush(c);
    }

    private Lead createLead(String name, String mobile, String district, LeadStatus status) {
        Lead l = new Lead();
        l.setCustomerName(name);
        l.setMobile(mobile);
        l.setDistrict(district);
        l.setState("Maharashtra");
        l.setAddress("100 Test Road");
        l.setConstructionWork("Painting");
        l.setStatus(status);
        return leadRepo.saveAndFlush(l);
    }

    private LeadAssignment assignLead(Lead lead, Contractor c, AssignmentStatus status, boolean interested) {
        LeadAssignment a = new LeadAssignment();
        a.setLead(lead);
        a.setContractor(c);
        a.setStatus(status);
        a.setIsInterested(interested);
        a.setExpiresAt(LocalDateTime.now().plusHours(48));
        return assignRepo.saveAndFlush(a);
    }

    @Test
    @DisplayName("Admins in both districts of a multi-district contractor see the contractor and their own district's sent leads")
    public void testBothDistrictAdminsSeeContractorAndOwnDistrictSentLeads() throws Exception {
        createAdmin("md_admin_nagpur", "9111100001", Role.ADMIN, "Nagpur", "Maharashtra");
        createAdmin("md_admin_pune", "9111100002", Role.ADMIN, "Pune", "Maharashtra");
        createAdmin("md_admin_wardha", "9111100003", Role.ADMIN, "Wardha", "Maharashtra");
        createAdmin("md_super_admin", "9111100004", Role.SUPER_ADMIN, "ALL", "ALL");

        Contractor multi = createMultiDistrictContractor("Nagpur", "Nagpur,Pune");

        Lead nagpurLead = createLead("MD Nagpur Customer", "9111330001", "Nagpur", LeadStatus.HOT);
        Lead puneLead = createLead("MD Pune Customer", "9111330002", "Pune", LeadStatus.WARM);

        assignLead(nagpurLead, multi, AssignmentStatus.ACCEPTED, false);
        assignLead(puneLead, multi, AssignmentStatus.SEND, true);

        em.flush();
        em.clear();

        // 1. Both admins see their own district's lead (with multi-district contractor attached) in Leads list
        mockMvc.perform(get("/api/admin/leads")
                        .param("search", "MD Nagpur Customer")
                        .with(user("md_admin_nagpur").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].district").value("Nagpur"))
                .andExpect(jsonPath("$.data.content[0].lastContractorName").value("MultiDistrict Builder 77"));

        mockMvc.perform(get("/api/admin/leads")
                        .param("search", "MD Pune Customer")
                        .with(user("md_admin_pune").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].district").value("Pune"))
                .andExpect(jsonPath("$.data.content[0].lastContractorName").value("MultiDistrict Builder 77"));

        // 2. Contractors list shows multi-district contractor to BOTH Nagpur Admin AND Pune Admin (even filtered by district=Pune),
        //    with performance counts scoped to each admin's district, while Wardha Admin cannot see them
        mockMvc.perform(get("/api/admin/contractors")
                        .param("search", "MultiDistrict Builder 77")
                        .with(user("md_admin_nagpur").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(multi.getId()))
                .andExpect(jsonPath("$.data.content[0].assignedCount").value(1))
                .andExpect(jsonPath("$.data.content[0].acceptedCount").value(1))
                .andExpect(jsonPath("$.data.content[0].hotLeadsCount").value(1))
                .andExpect(jsonPath("$.data.content[0].warmLeadsCount").value(0));

        mockMvc.perform(get("/api/admin/contractors")
                        .param("search", "MultiDistrict Builder 77")
                        .param("district", "Pune")
                        .with(user("md_admin_pune").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(multi.getId()))
                .andExpect(jsonPath("$.data.content[0].assignedCount").value(1))
                .andExpect(jsonPath("$.data.content[0].acceptedCount").value(0))
                .andExpect(jsonPath("$.data.content[0].totalInterestedLeads").value(1))
                .andExpect(jsonPath("$.data.content[0].hotLeadsCount").value(0))
                .andExpect(jsonPath("$.data.content[0].warmLeadsCount").value(1));

        mockMvc.perform(get("/api/admin/contractors")
                        .param("search", "MultiDistrict Builder 77")
                        .with(user("md_admin_wardha").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        // 3. BOTH Nagpur Admin and Pune Admin can open Contractor Profile & Subscription History; Wardha Admin is blocked
        mockMvc.perform(get("/api/admin/contractors/" + multi.getId())
                        .with(user("md_admin_nagpur").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedCount").value(1))
                .andExpect(jsonPath("$.data.hotLeadsCount").value(1));

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId())
                        .with(user("md_admin_pune").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedCount").value(1))
                .andExpect(jsonPath("$.data.warmLeadsCount").value(1))
                .andExpect(jsonPath("$.data.totalInterestedLeads").value(1));

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId() + "/subscriptions")
                        .with(user("md_admin_pune").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId())
                        .with(user("md_admin_wardha").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // 4. Contractor's Sent/Assigned Leads tab returns ONLY each admin's own district leads (and ALL for Super Admin)
        mockMvc.perform(get("/api/admin/contractors/" + multi.getId() + "/assignments")
                        .with(user("md_admin_nagpur").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].district").value("Nagpur"))
                .andExpect(jsonPath("$.data[0].customerName").value("MD Nagpur Customer"));

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId() + "/assignments")
                        .with(user("md_admin_pune").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].district").value("Pune"))
                .andExpect(jsonPath("$.data[0].customerName").value("MD Pune Customer"));

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId() + "/assignments")
                        .with(user("md_admin_wardha").roles("ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/admin/contractors/" + multi.getId() + "/assignments")
                        .with(user("md_super_admin").roles("SUPER_ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));
    }
}
