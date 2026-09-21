package com.axog.crm.repository;

import com.axog.crm.entity.Employee;
import com.axog.crm.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByUsername(String username);

    Optional<Employee> findByMobile(String mobile);

    boolean existsByUsername(String username);

    boolean existsByMobile(String mobile);

    @Query("SELECT e FROM Employee e WHERE " +
            "(:search IS NULL OR " +
            "  LOWER(e.name) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
            "  LOWER(e.username) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
            "  e.mobile LIKE CONCAT('%',:search,'%')" +
            ") AND " +
            "(:role IS NULL OR e.role = :role) AND " +
            "(:isActive IS NULL OR e.isActive = :isActive)")
    Page<Employee> findWithFilters(
            @Param("search") String search,
            @Param("role") Role role,
            @Param("isActive") Boolean isActive,
            Pageable pageable);

    long countByIsActive(boolean isActive);

    long countByRole(Role role);

    java.util.List<Employee> findByRoleAndIsActiveTrue(Role role);
}
