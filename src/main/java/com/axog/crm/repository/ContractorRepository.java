package com.axog.crm.repository;

import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContractorRepository extends JpaRepository<Contractor, Long> {

    Optional<Contractor> findByMobile(String mobile);

    boolean existsByMobile(String mobile);

    // ── filtered list ──────────────────────────────────────────────────────
    @Query("SELECT c FROM Contractor c WHERE " +
            "(:search IS NULL OR " +
            "  LOWER(c.contractorName) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
            "  c.mobile LIKE CONCAT('%',:search,'%') OR " +
            "  LOWER(c.firmName) LIKE LOWER(CONCAT('%',:search,'%'))) AND " +
            "(:district IS NULL OR LOWER(c.district) = LOWER(:district)) AND " +
            "(:status IS NULL OR c.status = :status)")
    Page<Contractor> findWithFilters(
            @Param("search") String search,
            @Param("district") String district,
            @Param("status") ContractorStatus status,
            Pageable pageable);

    // ── smart matching: same district, ordered by grade desc ────────────────
    @Query("SELECT c FROM Contractor c WHERE " +
            "c.status = 'ACTIVE' AND " +
            "c.subscriptionExpiry >= CURRENT_DATE AND " +
            "(LOWER(c.district) = LOWER(:district) OR " +
            " c.serviceDistricts LIKE CONCAT('%',:district,'%') OR " +
            " c.servicePincodes LIKE CONCAT('%',:pincode,'%')) " +
            "ORDER BY c.grade DESC, c.packageAmount DESC")
    List<Contractor> findMatchingContractors(
            @Param("district") String district,
            @Param("pincode") String pincode,
            Pageable pageable);

    // ── also match FREE_5YEAR plan (no expiry check needed) ─────────────────
    @Query("SELECT c FROM Contractor c WHERE " +
            "c.status = 'ACTIVE' AND " +
            "(c.subscriptionExpiry >= CURRENT_DATE OR c.packagePlan = 'FREE_5YEAR') AND " +
            "(LOWER(c.district) = LOWER(:district) OR " +
            " c.serviceDistricts LIKE CONCAT('%',:district,'%') OR " +
            " c.servicePincodes LIKE CONCAT('%',:pincode,'%')) " +
            "ORDER BY c.grade DESC, c.packageAmount DESC")
    List<Contractor> findActiveMatchingContractors(
            @Param("district") String district,
            @Param("pincode") String pincode,
            Pageable pageable);

    long countByStatus(ContractorStatus status);

    // ── contractor stats by district (for dashboard) ─────────────────────
    @Query("SELECT c.district, COUNT(c) FROM Contractor c " +
            "WHERE c.status = 'ACTIVE' GROUP BY c.district")
    List<Object[]> countActiveByDistrict();
}