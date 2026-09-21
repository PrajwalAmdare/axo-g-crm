package com.axog.crm.config;

import com.axog.crm.entity.Employee;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Only seed if no employees exist
        if (employeeRepository.count() == 0) {
            Employee superAdmin = new Employee();
            superAdmin.setName("Super Admin");
            superAdmin.setUsername("superadmin");
            superAdmin.setPassword(passwordEncoder.encode("Admin@123"));
            superAdmin.setMobile("9999999999");
            superAdmin.setEmail("admin@axog.in");
            superAdmin.setRole(Role.SUPER_ADMIN);
            superAdmin.setAssignedDistricts("ALL");
            superAdmin.setAssignedStates("ALL");
            superAdmin.setIsActive(true);

            employeeRepository.save(superAdmin);
            System.out.println("========================================");
            System.out.println("SUPER ADMIN CREATED");
            System.out.println("Username: superadmin");
            System.out.println("Password: Admin@123");
            System.out.println("========================================");
        }
    }
}
