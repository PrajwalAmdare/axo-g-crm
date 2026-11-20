package com.axog.crm.repository;

import com.axog.crm.entity.ProfileHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfileHistoryRepository extends JpaRepository<ProfileHistory, Long> {

    List<ProfileHistory> findByContractorIdOrderByCreatedAtDesc(Long contractorId);
}
