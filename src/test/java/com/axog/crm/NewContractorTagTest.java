package com.axog.crm;

import com.axog.crm.dto.response.AssignmentResponse;
import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.dto.response.LeadResponse;
import com.axog.crm.dto.response.MatchedContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.enums.AssignmentStatus;
import com.axog.crm.enums.ContractorAction;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.ContractorService;
import com.axog.crm.service.LeadAssignmentService;
import com.axog.crm.service.LeadService;
import com.axog.crm.service.SmartMatchingEngine;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class NewContractorTagTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SmartMatchingEngine matchingEngine;

    @Autowired
    private LeadAssignmentService assignmentService;

    @Autowired
    private ContractorService contractorService;

    @Autowired
    private LeadService leadService;

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private LeadAssignmentRepository assignRepo;

    @Autowired
    private EntityManager em;

    private Contractor createContractor(String name, String mobSuffix, ContractorStatus status, LocalDate expiry) {
        Contractor c = new Contractor();
        c.setContractorName(name);
        c.setFirmName(name + " Infra");
        c.setMobile("9555000" + mobSuffix);
        c.setAltMobile("9555100" + mobSuffix);
        c.setPincode("411042");
        c.setDistrict("NewTagDist");
        c.setState("Maharashtra");
        c.setStatus(status);
        c.setPackagePlan(PackagePlan.GOLDEN);
        c.setPackageAmount(12000);
        c.setSubscriptionExpiry(expiry);
        c.setWorkCategories("Civil");
        c.setGrade(4);
        c.setLatitude(new BigDecimal("18.5100"));
        c.setLongitude(new BigDecimal("73.8560"));
        c.setIsLazy(false);
        return contractorRepo.save(c);
    }

    private void forceCreatedAt(Long contractorId, LocalDateTime createdAt) {
        em.createNativeQuery("UPDATE contractors SET created_at = :ts WHERE id = :id")
                .setParameter("ts", createdAt)
                .setParameter("id", contractorId)
                .executeUpdate();
    }

    @Test
    @WithMockUser(username = "superadmin", roles = {"SUPER_ADMIN"})
    @DisplayName("Green 'New' contractor tag appears only during first 1 month of registration for active contractors")
    public void testNewContractorOneMonthWindowAcrossApis() throws Exception {
        Lead lead = new Lead();
        lead.setCustomerName("New Tag Customer");
        lead.setMobile("9555999001");
        lead.setAddress("Swargate");
        lead.setPincode("411042");
        lead.setDistrict("NewTagDist");
        lead.setState("Maharashtra");
        lead.setConstructionWork("Civil");
        lead.setStatus(LeadStatus.HOT);
        lead.setAssignmentStatus(AssignmentStatus.ACCEPTED);
        lead.setLatitude(new BigDecimal("18.5018"));
        lead.setLongitude(new BigDecimal("73.8580"));
        lead.setCreatedBy("superadmin");
        lead = leadRepo.save(lead);

        Contractor cBrandNew = createContractor("BrandNew Anil", "201", ContractorStatus.ACTIVE, LocalDate.now().plusMonths(3));
        Contractor cMonthEdge = createContractor("Boundary Sunil", "202", ContractorStatus.ACTIVE, LocalDate.now().plusMonths(3));
        Contractor cOlder = createContractor("OldTimer Vijay", "203", ContractorStatus.ACTIVE, LocalDate.now().plusMonths(3));
        Contractor cNewBanned = createContractor("NewButBanned Prakash", "204", ContractorStatus.BLOCKED, LocalDate.now().plusMonths(3));

        em.flush();
        forceCreatedAt(cMonthEdge.getId(), LocalDateTime.now().minusMonths(1));
        forceCreatedAt(cOlder.getId(), LocalDateTime.now().minusMonths(1).minusDays(1));

        LeadAssignment aNew = new LeadAssignment();
        aNew.setLead(lead);
        aNew.setContractor(cBrandNew);
        aNew.setStatus(AssignmentStatus.ACCEPTED);
        aNew.setContractorAction(ContractorAction.SITE_FINAL);
        aNew.setPhoneRevealed(true);
        aNew.setExpiresAt(LocalDateTime.now().plusHours(48));
        aNew.setAssignedBy("superadmin");
        assignRepo.save(aNew);

        LeadAssignment aOld = new LeadAssignment();
        aOld.setLead(lead);
        aOld.setContractor(cOlder);
        aOld.setStatus(AssignmentStatus.SEND);
        aOld.setPhoneRevealed(false);
        aOld.setExpiresAt(LocalDateTime.now().plusHours(48));
        aOld.setAssignedBy("superadmin");
        assignRepo.save(aOld);

        em.flush();
        em.clear();

        // 1. ContractorResponse
        ContractorResponse crNew = contractorService.getById(cBrandNew.getId());
        ContractorResponse crEdge = contractorService.getById(cMonthEdge.getId());
        ContractorResponse crOlder = contractorService.getById(cOlder.getId());
        ContractorResponse crBanned = contractorService.getById(cNewBanned.getId());

        assertTrue(Boolean.TRUE.equals(crNew.getIsNewContractor()), "Today registered active contractor must be marked New");
        assertTrue(Boolean.TRUE.equals(crEdge.getIsNewContractor()), "Contractor registered 1 month ago today must still be New");
        assertFalse(Boolean.TRUE.equals(crOlder.getIsNewContractor()), "Contractor registered > 1 month ago must NOT be New");
        assertFalse(Boolean.TRUE.equals(crBanned.getIsNewContractor()), "Banned contractor must NOT show New priority tag");

        // 2. SmartMatchingEngine (MatchedContractorResponse)
        List<MatchedContractorResponse> matched = matchingEngine.getMatchedContractors(lead.getId(), null);
        Map<Long, MatchedContractorResponse> matchedMap = matched.stream()
                .collect(Collectors.toMap(MatchedContractorResponse::getId, m -> m));

        assertTrue(Boolean.TRUE.equals(matchedMap.get(cBrandNew.getId()).getIsNewContractor()));
        assertTrue(Boolean.TRUE.equals(matchedMap.get(cMonthEdge.getId()).getIsNewContractor()));
        assertFalse(Boolean.TRUE.equals(matchedMap.get(cOlder.getId()).getIsNewContractor()));

        // 3. LeadAssignmentService (AssignmentResponse)
        List<AssignmentResponse> assignments = assignmentService.getAssignmentsForLead(lead.getId());
        Map<Long, AssignmentResponse> assignMap = assignments.stream()
                .collect(Collectors.toMap(AssignmentResponse::getContractorId, a -> a));
        assertTrue(Boolean.TRUE.equals(assignMap.get(cBrandNew.getId()).getIsNewContractor()));
        assertFalse(Boolean.TRUE.equals(assignMap.get(cOlder.getId()).getIsNewContractor()));

        // 4. LeadResponse
        LeadResponse lr = leadService.getLeadById(lead.getId());
        assertTrue(Boolean.TRUE.equals(lr.getFinalizedContractorIsNew()));

        // 5. REST JSON serialization check
        mockMvc.perform(get("/api/admin/leads/" + lead.getId() + "/contractors").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id==" + cBrandNew.getId() + ")].isNewContractor", hasItem(true)))
                .andExpect(jsonPath("$.data[?(@.id==" + cOlder.getId() + ")].isNewContractor", hasItem(false)));

        mockMvc.perform(get("/api/admin/contractors/" + cBrandNew.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isNewContractor").value(true));
    }
}
