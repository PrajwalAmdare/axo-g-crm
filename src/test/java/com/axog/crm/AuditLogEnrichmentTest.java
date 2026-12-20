package com.axog.crm;

import com.axog.crm.controller.api.AuditLogApiController;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.dto.response.AuditLogResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.AuditLog;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Lead;
import com.axog.crm.repository.AuditLogRepository;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuditLogEnrichmentTest {

    @Mock
    private AuditLogRepository auditRepo;

    @Mock
    private EmployeeRepository employeeRepo;

    @Mock
    private ContractorRepository contractorRepo;

    @Mock
    private LeadRepository leadRepo;

    @InjectMocks
    private AuditLogApiController controller;

    @Test
    @SuppressWarnings("unchecked")
    public void testAuditLogsEnrichedWithAdminAndContractorNames() {
        Employee admin = new Employee();
        admin.setId(5L);
        admin.setUsername("puneadmin");
        admin.setName("Rahul Admin");

        Contractor contractor = new Contractor();
        contractor.setId(12L);
        contractor.setContractorName("Vijay Patil");

        Lead lead = new Lead();
        lead.setId(99L);
        lead.setCustomerName("Suresh Customer");

        AuditLog contractorLog = new AuditLog();
        contractorLog.setId(1L);
        contractorLog.setAction("GRADE_CHANGE");
        contractorLog.setEntityType("CONTRACTOR");
        contractorLog.setEntityId(12L);
        contractorLog.setPerformedBy("puneadmin");

        AuditLog contractorActorLog = new AuditLog();
        contractorActorLog.setId(2L);
        contractorActorLog.setAction("MARKED_INTERESTED");
        contractorActorLog.setEntityType("LEAD");
        contractorActorLog.setEntityId(99L);
        contractorActorLog.setPerformedBy("contractor_12");

        when(auditRepo.findWithFilters(any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(contractorLog, contractorActorLog)));
        when(employeeRepo.findAll()).thenReturn(Collections.singletonList(admin));
        when(contractorRepo.findAllById(anyIterable())).thenReturn(Collections.singletonList(contractor));
        when(leadRepo.findAllById(anyIterable())).thenReturn(Collections.singletonList(lead));

        ResponseEntity<?> res = controller.list("", "", "", null, null, 0, 30);
        ApiResponse<PagedResponse<AuditLogResponse>> body = (ApiResponse<PagedResponse<AuditLogResponse>>) res.getBody();
        List<AuditLogResponse> content = body.getData().getContent();

        assertEquals(2, content.size());

        AuditLogResponse first = content.get(0);
        assertEquals("Vijay Patil", first.getContractorName());
        assertEquals("Vijay Patil", first.getEntityName());
        assertEquals("Rahul Admin", first.getAdminName());
        assertEquals("Rahul Admin", first.getPerformedByName());

        AuditLogResponse second = content.get(1);
        assertEquals("Suresh Customer", second.getEntityName());
        assertEquals("Vijay Patil", second.getContractorName());
        assertEquals("Vijay Patil", second.getPerformedByName());
    }
}
