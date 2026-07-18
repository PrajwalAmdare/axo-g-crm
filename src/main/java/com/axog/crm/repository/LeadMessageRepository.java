package com.axog.crm.repository;

import com.axog.crm.entity.LeadMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadMessageRepository extends JpaRepository<LeadMessage, Long> {
    List<LeadMessage> findByLeadIdOrderByCreatedAtAsc(Long leadId);
}
