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

        // Find contractor by their WhatsApp/alternate mobile number
        Optional<Contractor> findByAltMobile(String altMobile);

    Optional<Contractor> findByMobile(String mobile);

    boolean existsByMobile(String mobile);

    boolean existsByAltMobile(String altMobile);

    boolean existsByMobileAndIdNot(String mobile, Long id);

    Optional<Contractor> findByMobileOrAltMobile(String mobile, String altMobile);

    // Self-registration queries
    List<Contractor> findBySelfRegisteredTrueAndRegistrationStatusOrderByCreatedAtDesc(
                    com.axog.crm.enums.RegistrationStatus status);

    List<Contractor> findBySelfRegisteredTrueOrderByCreatedAtDesc();

    @Query("SELECT c FROM Contractor c WHERE c.selfRegistered = true AND " +
                    "(:status IS NULL OR c.registrationStatus = :status) AND " +
                    "(:allDistricts = true OR c.district IN :districts)")
    Page<Contractor> findSelfRegistered(
                    @Param("status") com.axog.crm.enums.RegistrationStatus status,
                    @Param("allDistricts") boolean allDistricts,
                    @Param("districts") List<String> districts,
                    Pageable pageable);

    @Query("SELECT COUNT(c) FROM Contractor c WHERE c.selfRegistered = true AND " +
                    "c.registrationStatus = :status AND " +
                    "(:allDistricts = true OR c.district IN :districts)")
    long countRegistrations(
                    @Param("status") com.axog.crm.enums.RegistrationStatus status,
                    @Param("allDistricts") boolean allDistricts,
                    @Param("districts") List<String> districts);

    // ── filtered list ──────────────────────────────────────────────────────
    @Query("SELECT c FROM Contractor c WHERE " +
            "(:search IS NULL OR " +
            "  LOWER(c.contractorName) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
            "  c.mobile LIKE CONCAT('%',:search,'%') OR " +
            "  LOWER(c.firmName) LIKE LOWER(CONCAT('%',:search,'%'))) AND " +
            "(:stateName IS NULL OR LOWER(c.state) LIKE LOWER(CONCAT('%',:stateName,'%'))) AND " +
            "(:district IS NULL OR LOWER(c.district) LIKE LOWER(CONCAT('%',:district,'%'))) AND " +
            "(:status IS NULL OR " +
            " (:status = :paramActive AND c.status = :status AND (c.subscriptionExpiry >= CURRENT_DATE OR c.packagePlan = com.axog.crm.enums.PackagePlan.FREE_5YEAR)) OR " +
            " (:status = :paramExpired AND (c.status = :status OR (c.status = :paramActive AND c.subscriptionExpiry < CURRENT_DATE AND (c.packagePlan IS NULL OR c.packagePlan != com.axog.crm.enums.PackagePlan.FREE_5YEAR)))) OR " +
            " (:status != :paramActive AND :status != :paramExpired AND c.status = :status)) AND " +
            "(:work IS NULL OR LOWER(c.workCategories) LIKE LOWER(CONCAT('%',:work,'%'))) AND " +
            "(:hasInterested IS NULL OR (:hasInterested = true AND c.totalInterestedLeads > 0) OR (:hasInterested = false AND c.totalInterestedLeads = 0)) AND " +
            "(:fromDate IS NULL OR c.createdAt >= :fromDate) AND " +
                    "(:toDate IS NULL OR c.createdAt <= :toDate) AND " +
                    "(:allDistricts = true OR c.district IN :districts)")
    Page<Contractor> findWithFilters(
            @Param("search") String search,
            @Param("stateName") String stateName,
            @Param("district") String district,
            @Param("status") ContractorStatus status,
            @Param("paramActive") ContractorStatus paramActive,
            @Param("paramExpired") ContractorStatus paramExpired,
            @Param("work") String work,
            @Param("hasInterested") Boolean hasInterested,
            @Param("fromDate") java.time.LocalDateTime fromDate,
            @Param("toDate") java.time.LocalDateTime toDate,
                    @Param("allDistricts") boolean allDistricts,
                    @Param("districts") List<String> districts,
            Pageable pageable);

    // ── smart matching: same district, ordered by grade desc ────────────────
    @Query("SELECT c FROM Contractor c WHERE " +
            "c.status IN (com.axog.crm.enums.ContractorStatus.ACTIVE, com.axog.crm.enums.ContractorStatus.LAZY_PROFILE) AND " +
            "c.subscriptionExpiry >= CURRENT_DATE AND " +
            "(LOWER(c.district) = LOWER(:district) OR " +
                    " LOWER(c.serviceDistricts) LIKE LOWER(CONCAT('%',:district,',%')) OR " +
                    " LOWER(c.serviceDistricts) LIKE LOWER(CONCAT('%,',:district,'%')) OR " +
                    " LOWER(c.serviceDistricts) = LOWER(:district) OR " +
                    " c.servicePincodes LIKE CONCAT('%',:pincode,',%') OR " +
                    " c.servicePincodes LIKE CONCAT('%,',:pincode,'%') OR " +
                    " c.servicePincodes = :pincode) " +
            "ORDER BY c.isLazy ASC, c.grade DESC, c.packageAmount DESC")
    List<Contractor> findMatchingContractors(
            @Param("district") String district,
            @Param("pincode") String pincode,
            Pageable pageable);

    // ── also match FREE_5YEAR plan (no expiry check needed) ─────────────────
    @Query("SELECT c FROM Contractor c WHERE " +
            "c.status IN (com.axog.crm.enums.ContractorStatus.ACTIVE, com.axog.crm.enums.ContractorStatus.LAZY_PROFILE) AND " +
            "(c.subscriptionExpiry >= CURRENT_DATE OR c.packagePlan = com.axog.crm.enums.PackagePlan.FREE_5YEAR) AND " +
                    "(LOWER(c.district) = LOWER(:district) OR " +
                    " LOWER(c.serviceDistricts) LIKE LOWER(CONCAT('%',:district,',%')) OR " +
                    " LOWER(c.serviceDistricts) LIKE LOWER(CONCAT('%,',:district,'%')) OR " +
                    " LOWER(c.serviceDistricts) = LOWER(:district)) " +
            "ORDER BY c.isLazy ASC, c.grade DESC, c.packageAmount DESC")
    List<Contractor> findActiveMatchingContractors(
                    @Param("district") String district,
            Pageable pageable);

    @Query("SELECT c FROM Contractor c WHERE " +
                    "c.status = :status AND " +
                    "(LOWER(c.district) = LOWER(:district) OR " +
                    " LOWER(c.serviceDistricts) LIKE LOWER(CONCAT('%',:district,',%')) OR " +
                    " LOWER(c.serviceDistricts) LIKE LOWER(CONCAT('%,',:district,'%')) OR " +
                    " LOWER(c.serviceDistricts) = LOWER(:district)) " +
                    "ORDER BY c.isLazy ASC, c.grade DESC, c.packageAmount DESC")
    List<Contractor> findMatchingContractorsByStatus(
                    @Param("district") String district,
                    @Param("status") com.axog.crm.enums.ContractorStatus status,
                    Pageable pageable);

    @Query("SELECT COUNT(c) FROM Contractor c WHERE " +
            "(:status IS NULL OR " +
            " (:status = :paramActive AND c.status = :status AND (c.subscriptionExpiry >= CURRENT_DATE OR c.packagePlan = com.axog.crm.enums.PackagePlan.FREE_5YEAR)) OR " +
            " (:status = :paramExpired AND (c.status = :status OR (c.status = :paramActive AND c.subscriptionExpiry < CURRENT_DATE AND (c.packagePlan IS NULL OR c.packagePlan != com.axog.crm.enums.PackagePlan.FREE_5YEAR)))) OR " +
            " (:status != :paramActive AND :status != :paramExpired AND c.status = :status)) AND " +
            "(:allDistricts = true OR c.district IN :districts)")
    long countByFilters(
            @Param("status") ContractorStatus status,
            @Param("paramActive") ContractorStatus paramActive,
            @Param("paramExpired") ContractorStatus paramExpired,
            @Param("allDistricts") boolean allDistricts,
            @Param("districts") List<String> districts);

    @Query("SELECT COUNT(c) FROM Contractor c WHERE " +
                    "c.status = :status AND " +
                    "(:allDistricts = true OR c.district IN :districts) AND " +
                    "c.createdAt >= CURRENT_DATE")
    long countTodayByStatus(
                    @Param("status") ContractorStatus status,
                    @Param("allDistricts") boolean allDistricts,
                    @Param("districts") List<String> districts);

    // ── GPS-based fallback: all active contractors with coordinates ──────────
    @Query("SELECT c FROM Contractor c WHERE " +
            "c.status IN (com.axog.crm.enums.ContractorStatus.ACTIVE, com.axog.crm.enums.ContractorStatus.LAZY_PROFILE) AND " +
            "(c.subscriptionExpiry >= CURRENT_DATE OR c.packagePlan = com.axog.crm.enums.PackagePlan.FREE_5YEAR) AND " +
            "c.latitude IS NOT NULL AND c.longitude IS NOT NULL " +
            "ORDER BY c.isLazy ASC, c.grade DESC, c.packageAmount DESC")
    List<Contractor> findAllActiveWithGps();
}
