package com.axog.crm.repository;

import com.axog.crm.entity.LeadMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadMessageRepository extends JpaRepository<LeadMessage, Long> {
    List<LeadMessage> findByLeadIdOrderByCreatedAtAsc(Long leadId);

    @org.springframework.data.jpa.repository.Query("SELECT m FROM LeadMessage m WHERE m.senderType = :senderType AND m.status = :status " +
           "AND (:allStates = true OR m.lead.state IN :states) " +
           "AND (:allDistricts = true OR m.lead.district IN :districts) " +
           "ORDER BY m.createdAt DESC")
    List<LeadMessage> findUnreadMessages(@org.springframework.data.repository.query.Param("senderType") String senderType,
                                         @org.springframework.data.repository.query.Param("status") String status,
                                         @org.springframework.data.repository.query.Param("allStates") boolean allStates,
                                         @org.springframework.data.repository.query.Param("states") List<String> states,
                                         @org.springframework.data.repository.query.Param("allDistricts") boolean allDistricts,
                                         @org.springframework.data.repository.query.Param("districts") List<String> districts);
}
