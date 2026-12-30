package com.axog.crm.repository;

import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Custom repository queries for contractors supporting multi-district visibility
 * across both primary {@code district} and comma-separated {@code serviceDistricts}.
 */
public interface ContractorRepositoryCustom {

    Page<Contractor> findWithFilters(
            String search,
            String district,
            ContractorStatus status,
            ContractorStatus paramActive,
            ContractorStatus paramExpired,
            String work,
            Boolean hasInterested,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            boolean allDistricts,
            List<String> districts,
            Pageable pageable);

    Page<Contractor> findWithFilters(
            String search,
            String state,
            String district,
            ContractorStatus status,
            ContractorStatus paramActive,
            ContractorStatus paramExpired,
            String work,
            Boolean hasInterested,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            boolean allDistricts,
            List<String> districts,
            Pageable pageable);

    long countByFilters(
            ContractorStatus status,
            ContractorStatus paramActive,
            ContractorStatus paramExpired,
            boolean allDistricts,
            List<String> districts);

    long countTodayByStatus(
            ContractorStatus status,
            boolean allDistricts,
            List<String> districts);

    Page<Contractor> findUnpaidWithFilters(
            String search,
            String state,
            String district,
            String work,
            Boolean hasInterested,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            boolean allDistricts,
            List<String> districts,
            Pageable pageable);

    long countUnpaid(
            boolean allDistricts,
            List<String> districts);
}
