package com.axog.crm.repository;

import com.axog.crm.entity.Lead;
import com.axog.crm.enums.LeadStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {

        // ── Main filtered query ──────────────────────────────────────────────
        // allDistricts = true → SUPER_ADMIN (skip district filter)
        // allDistricts = false → Employee (filter by their district list)
        @Query("SELECT l FROM Lead l WHERE " +
                        "(:status IS NULL OR l.status = :status) AND " +
                        "(:district IS NULL OR LOWER(l.district) LIKE LOWER(CONCAT('%',:district,'%'))) AND " +
                        "(:stateName IS NULL OR LOWER(l.state) LIKE LOWER(CONCAT('%',:stateName,'%'))) AND " +
                        "(:search IS NULL OR (" +
                        "    LOWER(l.customerName) LIKE LOWER(CONCAT('%',:search,'%')) OR " +
                        "    l.mobile LIKE CONCAT('%',:search,'%') OR " +
                        "    LOWER(l.address) LIKE LOWER(CONCAT('%',:search,'%'))" +
                        ")) AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        Page<Lead> findWithFilters(
                        @Param("status") LeadStatus status,
                        @Param("district") String district,
                        @Param("stateName") String stateName,
                        @Param("search") String search,
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts,
                        Pageable pageable);

        // ── Count per status (respects district binding) ─────────────────────
        @Query("SELECT l.status, COUNT(l) FROM Lead l WHERE " +
                        "(:allDistricts = true OR l.district IN :districts) " +
                        "GROUP BY l.status")
        List<Object[]> countGroupedByStatus(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);

        // ── Distinct districts (for filter dropdown) ─────────────────────────
        @Query("SELECT DISTINCT l.district FROM Lead l " +
                        "WHERE l.district IS NOT NULL ORDER BY l.district")
        List<String> findDistinctDistricts();

        // ── Simple count by status ────────────────────────────────────────────
        long countByStatus(LeadStatus status);

        // ── Today's leads ─────────────────────────────────────────────────────
        @Query("SELECT COUNT(l) FROM Lead l WHERE " +
                        "FUNCTION('DATE', l.createdAt) = CURRENT_DATE AND " +
                        "(:allDistricts = true OR l.district IN :districts)")
        long countTodayLeads(
                        @Param("allDistricts") boolean allDistricts,
                        @Param("districts") List<String> districts);
}