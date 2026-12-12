package com.axog.crm;

import com.axog.crm.entity.Employee;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Lead;
import com.axog.crm.enums.Role;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.RegistrationStatus;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.SubscriptionPackageRepository;
import com.axog.crm.entity.SubscriptionPackage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.time.LocalDate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class DataSeederTest {

    @Autowired private EmployeeRepository adminRepo;
    @Autowired private ContractorRepository contractorRepo;
    @Autowired private LeadRepository leadRepo;
    @Autowired private SubscriptionPackageRepository packageRepo;
    @Autowired private PasswordEncoder encoder;

    @Test
    @Disabled("Disabled to prevent seeding dummy admins into the CRM database")
    @Transactional
    @Rollback(false)
    public void seedData() {
        List<String> districts = Arrays.asList("Nagpur", "Pune", "Mumbai", "Nashik");

        // 1. Create a Super Admin if not exists
        if (!adminRepo.existsByUsername("superadmin")) {
            Employee superAdmin = new Employee();
            superAdmin.setUsername("superadmin");
            superAdmin.setName("Super Admin User");
            superAdmin.setPassword(encoder.encode("admin123"));
            superAdmin.setRole(Role.SUPER_ADMIN);
            superAdmin.setAssignedDistricts("ALL");
            superAdmin.setIsActive(true);
            superAdmin.setMobile("0000000001");
            adminRepo.save(superAdmin);
        }

        int contractorIdCounter = 1000;

        for (String district : districts) {
            // 2. Create Admin for district
            String adminUser = "admin_" + district.toLowerCase();
            if (!adminRepo.existsByUsername(adminUser)) {
                Employee admin = new Employee();
                admin.setUsername(adminUser);
                admin.setName("Admin " + district);
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setAssignedDistricts(district);
                admin.setIsActive(true);
                admin.setMobile("1" + String.format("%09d", Math.abs((adminUser + "seed").hashCode()) % 1000000000L));
                adminRepo.save(admin);
            }

            // 3. Create 3 Contractors per district with different packages
            PackagePlan[] plans = {PackagePlan.COPPER, PackagePlan.SILVER, PackagePlan.GOLDEN};
            for (int i = 0; i < 3; i++) {
                String mobile = "98" + district.substring(0,2).toUpperCase() + contractorIdCounter++;
                if (!contractorRepo.existsByMobile(mobile)) {
                    Contractor c = new Contractor();
                    c.setContractorName("Contractor " + plans[i].name() + " " + district);
                    c.setMobile(mobile);
                    c.setAltMobile("77" + mobile.substring(2));
                    c.setPincode("40000" + i);
                    c.setDistrict(district);
                    c.setState("Maharashtra");
                    c.setPackagePlan(plans[i]);
                    int amt = (plans[i] == PackagePlan.COPPER) ? 0 : (plans[i] == PackagePlan.SILVER ? 2000 : 5000);
                    c.setPackageAmount(amt);
                    c.setStatus(ContractorStatus.ACTIVE);
                    c.setRegistrationStatus(RegistrationStatus.APPROVED);
                    c.setSubscriptionStart(LocalDate.now().minusDays(10));
                    c.setSubscriptionExpiry(LocalDate.now().plusMonths(6));
                    contractorRepo.save(c);
                }
            }

            // 4. Create 5 Leads per district
            for (int i = 1; i <= 5; i++) {
                String mobile = "88" + district.substring(0, 2).toUpperCase() + (contractorIdCounter + i);
                if (!leadRepo.existsByMobile(mobile)) {
                    Lead l = new Lead();
                    l.setCustomerName("Customer " + i + " " + district);
                    l.setMobile(mobile);
                    l.setDistrict(district);
                    l.setState("Maharashtra");
                    l.setAddress("Street " + i + " " + district);
                    l.setConstructionWork("Civil");
                    l.setBudget("100000");
                    l.setStatus(i % 3 == 0 ? com.axog.crm.enums.LeadStatus.HOT
                            : (i % 3 == 1 ? com.axog.crm.enums.LeadStatus.WARM : com.axog.crm.enums.LeadStatus.COLD));
                    leadRepo.save(l);
                }
            }
            contractorIdCounter += 5;

            // 5. Create Subscription Packages for district
            createPackage(district, "Silver " + district, 2000, 365, PackagePlan.SILVER);
            createPackage(district, "Golden " + district, 5000, 365, PackagePlan.GOLDEN);
        }
    }

    private void createPackage(String district, String name, int price, int days, PackagePlan type) {
        if (!packageRepo.existsByPackageNameAndDistrict(name, district)) {
            SubscriptionPackage p = new SubscriptionPackage();
            p.setPackageName(name);
            p.setPrice(price);
            p.setDurationDays(days);
            p.setDistrict(district);
            p.setState("Maharashtra");
            p.setPlanType(type);
            p.setIsActive(true);
            p.setDescription("Package for " + district);
            packageRepo.save(p);
        }
    }
}
