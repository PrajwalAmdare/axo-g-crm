package com.axog.crm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class SubscriptionApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContractorRepository contractorRepo;

    private String testMobile = "9999988888";

    @BeforeEach
    public void setup() {
        // Create a test contractor
        if (!contractorRepo.existsByMobile(testMobile)) {
            Contractor c = new Contractor();
            c.setContractorName("Test Contractor");
            c.setMobile(testMobile);
            c.setAltMobile("1111122222");
            c.setDistrict("Nagpur");
            c.setState("Maharashtra");
            c.setPincode("440001");
            c.setPackagePlan(PackagePlan.GOLDEN);
            c.setSubscriptionStart(LocalDate.now().minusDays(30));
            c.setSubscriptionExpiry(LocalDate.now().plusDays(335));
            contractorRepo.save(c);
        }
    }


}
