package com.axog.crm.service;

import com.axog.crm.entity.PaymentOrder;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.PaymentOrderRepository;
import com.axog.crm.repository.SubscriptionPackageRepository;
import com.axog.crm.repository.SubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final ContractorRepository contractorRepo;
    private final PaymentOrderRepository paymentRepo;
    private final SubscriptionPackageRepository packageRepo;
    private final SubscriptionRepository subscriptionRepo;
    private final AuditLogService audit;
    private final SettingsService settingsService;

    @Autowired
    public PaymentService(ContractorRepository contractorRepo,
                          PaymentOrderRepository paymentRepo,
                          SubscriptionPackageRepository packageRepo,
                          SubscriptionRepository subscriptionRepo,
                          AuditLogService audit,
                          SettingsService settingsService) {
        this.contractorRepo = contractorRepo;
        this.paymentRepo = paymentRepo;
        this.packageRepo = packageRepo;
        this.subscriptionRepo = subscriptionRepo;
        this.audit = audit;
        this.settingsService = settingsService;
    }

    // Plan → amount in paise
    private static final Map<PackagePlan, Integer> PLAN_PRICES = new HashMap<>();
    static {
        PLAN_PRICES.put(PackagePlan.STANDARD, 200000); // ₹2,000
        PLAN_PRICES.put(PackagePlan.PREMIUM, 500000); // ₹5,000
        PLAN_PRICES.put(PackagePlan.COPPER, 100000); // ₹1,000
        PLAN_PRICES.put(PackagePlan.SILVER, 200000); // ₹2,000
        PLAN_PRICES.put(PackagePlan.GOLDEN, 500000); // ₹5,000
        PLAN_PRICES.put(PackagePlan.PLATINUM, 1000000); // ₹10,000
        PLAN_PRICES.put(PackagePlan.DIMAND, 1500000); // ₹15,000
    }

    @Transactional
    public Map<String, Object> createOrder(Long contractorId, String planStr) throws Exception {
        throw new BadRequestException("Online payments are disabled.");
    }

    @Transactional
    public Map<String, Object> createOrderFromPackage(Long contractorId, Long packageId) throws Exception {
        throw new BadRequestException("Online payments are disabled.");
    }

    @Transactional
    public Map<String, Object> verifyAndActivate(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) throws Exception {
        throw new BadRequestException("Online payments are disabled.");
    }

    @Transactional
    public void handleWebhook(String payload, String signature) throws Exception {
        throw new BadRequestException("Webhooks are disabled.");
    }

    public List<Map<String, Object>> getHistory(Long contractorId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (PaymentOrder po : paymentRepo.findByContractorIdOrderByCreatedAtDesc(contractorId)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", po.getId());
            m.put("orderId", po.getRazorpayOrderId());
            m.put("paymentId", po.getRazorpayPaymentId());
            m.put("plan", po.getPlan());
            m.put("amount", po.getAmount() != null ? po.getAmount() / 100 : 0); // rupees
            m.put("status", po.getStatus());
            m.put("paidAt", po.getPaidAt());
            m.put("createdAt", po.getCreatedAt());
            result.add(m);
        }
        return result;
    }
}