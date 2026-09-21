package com.axog.crm;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.entity.LeadAssignment;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.service.LeadAssignmentService;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.RegistrationStatus;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@Transactional
public class InterestedLeadServiceTest {

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private LeadAssignmentRepository assignmentRepo;

    @Autowired
    private LeadAssignmentService assignmentService;

    @Test
    @WithMockUser(username = "contractor_test", roles = {"CONTRACTOR"})
    public void testMarkLeadAsInterested() {
        // 1. Setup Data
        Contractor c = new Contractor();
        c.setContractorName("Test Contractor Int");
        c.setMobile("9999999991");
        c.setAltMobile("9999999992");
        c.setDistrict("Nagpur");
        c.setState("Maharashtra");
        c.setPincode("440001");
        c.setWorkCategories("Civil");
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegistrationStatus(RegistrationStatus.APPROVED);
        c = contractorRepo.save(c);

        Lead l = new Lead();
        l.setCustomerName("Test Lead Int");
        l.setMobile("8888888881");
        l.setDistrict("Nagpur");
        l.setState("Maharashtra");
        l.setAddress("123 Test St");
        l.setPincode("440001");
        l.setConstructionWork("Civil");
        l.setStatus(com.axog.crm.enums.LeadStatus.HOT);
        l = leadRepo.save(l);

        LeadAssignment a = new LeadAssignment();
        a.setLead(l);
        a.setContractor(c);
        a.setStatus(com.axog.crm.enums.AssignmentStatus.ACCEPTED);
        a.setExpiresAt(java.time.LocalDateTime.now().plusDays(1));
        a = assignmentRepo.save(a);

        Long contractorId = c.getId();
        Long assignmentId = a.getId();
        Long leadId = l.getId();

        // 2. Mark as Interested
        assignmentService.markLeadAsInterested(assignmentId, contractorId);

        // 3. Verify LeadAssignment Entity is updated
        LeadAssignment updatedAssignment = assignmentRepo.findById(assignmentId).get();
        assertTrue(updatedAssignment.getIsInterested());

        // 4. Verify Contractor Entity stats
        Contractor updatedContractor = contractorRepo.findById(contractorId).get();
        assertEquals(1, updatedContractor.getTotalInterestedLeads());
        
        System.out.println("TEST PASSED: Lead isInterested=true, totalInterestedLeads=" + updatedContractor.getTotalInterestedLeads());
    }
}
