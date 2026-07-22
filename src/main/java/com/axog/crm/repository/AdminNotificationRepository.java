package com.axog.crm.repository;

import com.axog.crm.entity.AdminNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdminNotificationRepository extends JpaRepository<AdminNotification, Long> {
    List<AdminNotification> findByIsReadOrderByCreatedAtDesc(Boolean isRead);
    long countByIsRead(Boolean isRead);
}
