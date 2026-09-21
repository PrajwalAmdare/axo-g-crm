package com.axog.crm.repository;

import com.axog.crm.entity.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    Optional<PaymentOrder> findByRazorpayOrderId(String orderId);

    List<PaymentOrder> findByContractorIdOrderByCreatedAtDesc(Long contractorId);
}
