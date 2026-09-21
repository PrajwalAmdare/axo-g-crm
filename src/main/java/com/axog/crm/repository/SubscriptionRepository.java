package com.axog.crm.repository;

import com.axog.crm.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByContractorIdOrderByCreatedAtDesc(Long contractorId);
}
