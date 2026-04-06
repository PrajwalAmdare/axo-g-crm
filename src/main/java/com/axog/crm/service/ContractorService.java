package com.axog.crm.service;

import com.axog.crm.dto.request.*;
import com.axog.crm.dto.response.ContractorResponse;
import com.axog.crm.dto.response.PagedResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.Subscription;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContractorService {

    @Autowired
    private ContractorRepository contractorRepo;
    @Autowired
    private SubscriptionRepository subRepo;
    @Autowired
    private EmployeeRepository empRepo;
    @Autowired
    private AuditLogService audit;

    private String currentUser() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // ── CREATE ────────────────────────────────────────────────────────────
    @Transactional
    public ContractorResponse create(ContractorCreateRequest req) {
        if (contractorRepo.existsByMobile(req.getMobile()))
            throw new RuntimeException("Mobile '" + req.getMobile() + "' already registered");

        Contractor c = new Contractor();
        c.setContractorName(req.getContractorName());
        c.setFirmName(req.getFirmName());
        c.setMobile(req.getMobile());
        c.setAltMobile(req.getAltMobile());
        c.setEmail(req.getEmail());
        c.setHomeAddress(req.getHomeAddress());
        c.setOfficeAddress(req.getOfficeAddress());
        c.setPincode(req.getPincode());
        c.setDistrict(req.getDistrict());
        c.setState(req.getState());
        c.setLatitude(req.getLatitude());
        c.setLongitude(req.getLongitude());
        c.setServicePincodes(req.getServicePincodes());
        c.setServiceDistricts(req.getServiceDistricts());
        c.setExperienceYears(req.getExperienceYears());
        c.setGstNumber(req.getGstNumber());
        c.setWorkCategories(req.getWorkCategories());
        c.setGrade(req.getGrade() != null ? req.getGrade() : 0);
        c.setPackagePlan(req.getPackagePlan() != null ? req.getPackagePlan() : PackagePlan.BASIC);
        c.setPackageAmount(req.getPackageAmount() != null ? req.getPackageAmount() : 0);
        c.setStatus(ContractorStatus.ACTIVE);
        c.setRegisteredBy(currentUser());

        // Set registered by employee
        empRepo.findByUsername(currentUser()).ifPresent(c::setRegisteredByEmployee);

        // Subscription dates if provided
        if (req.getSubscriptionStart() != null && !req.getSubscriptionStart().isEmpty())
            c.setSubscriptionStart(LocalDate.parse(req.getSubscriptionStart()));
        if (req.getSubscriptionExpiry() != null && !req.getSubscriptionExpiry().isEmpty())
            c.setSubscriptionExpiry(LocalDate.parse(req.getSubscriptionExpiry()));

        // Auto-set expiry for BASIC (no expiry needed)
        if (c.getPackagePlan() == PackagePlan.BASIC && c.getSubscriptionExpiry() == null)
            c.setSubscriptionExpiry(LocalDate.now().plusYears(1));

        Contractor saved = contractorRepo.save(c);

        audit.log("CONTRACTOR_REGISTERED", "CONTRACTOR", saved.getId(),
                null, saved.getContractorName(), null);

        return ContractorResponse.from(saved);
    }

    // ── LIST ──────────────────────────────────────────────────────────────
    public PagedResponse<ContractorResponse> list(
            String search, String district, String status, int page, int size) {

        ContractorStatus statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = ContractorStatus.valueOf(status);
            } catch (IllegalArgumentException ignored) {
            }
        }

        Page<Contractor> pg = contractorRepo.findWithFilters(
                blankNull(search), blankNull(district), statusEnum,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return PagedResponse.from(pg.map(ContractorResponse::from));
    }

    // ── GET BY ID ─────────────────────────────────────────────────────────
    public ContractorResponse getById(Long id) {
        return ContractorResponse.from(findOrThrow(id));
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    @Transactional
    public ContractorResponse update(Long id, ContractorCreateRequest req) {
        Contractor c = findOrThrow(id);

        if (req.getContractorName() != null)
            c.setContractorName(req.getContractorName());
        if (req.getFirmName() != null)
            c.setFirmName(req.getFirmName());
        if (req.getAltMobile() != null)
            c.setAltMobile(req.getAltMobile());
        if (req.getEmail() != null)
            c.setEmail(req.getEmail());
        if (req.getHomeAddress() != null)
            c.setHomeAddress(req.getHomeAddress());
        if (req.getOfficeAddress() != null)
            c.setOfficeAddress(req.getOfficeAddress());
        if (req.getServicePincodes() != null)
            c.setServicePincodes(req.getServicePincodes());
        if (req.getServiceDistricts() != null)
            c.setServiceDistricts(req.getServiceDistricts());
        if (req.getWorkCategories() != null)
            c.setWorkCategories(req.getWorkCategories());
        if (req.getExperienceYears() != null)
            c.setExperienceYears(req.getExperienceYears());
        if (req.getGstNumber() != null)
            c.setGstNumber(req.getGstNumber());
        if (req.getLatitude() != null)
            c.setLatitude(req.getLatitude());
        if (req.getLongitude() != null)
            c.setLongitude(req.getLongitude());

        return ContractorResponse.from(contractorRepo.save(c));
    }

    // ── UPDATE GRADE ──────────────────────────────────────────────────────
    @Transactional
    public ContractorResponse updateGrade(Long id, GradeUpdateRequest req) {
        Contractor c = findOrThrow(id);
        int old = c.getGrade();
        c.setGrade(req.getGrade());
        Contractor saved = contractorRepo.save(c);

        // AUDIT LOG — mandatory per contract
        audit.log("GRADE_CHANGE", "CONTRACTOR", id,
                String.valueOf(old), String.valueOf(req.getGrade()),
                req.getReason());

        // 3 finals → auto Free 5-Year membership
        checkFiveYearEligibility(saved);

        return ContractorResponse.from(saved);
    }

    // ── BLOCK ─────────────────────────────────────────────────────────────
    @Transactional
    public ContractorResponse block(Long id, BlockRequest req) {
        Contractor c = findOrThrow(id);
        c.setStatus(ContractorStatus.BLOCKED);
        c.setBlockReason(req.getReason());
        Contractor saved = contractorRepo.save(c);
        audit.log("BLOCK", "CONTRACTOR", id,
                "ACTIVE", "BLOCKED", req.getReason());
        return ContractorResponse.from(saved);
    }

    // ── UNBLOCK ───────────────────────────────────────────────────────────
    @Transactional
    public ContractorResponse unblock(Long id) {
        Contractor c = findOrThrow(id);
        c.setStatus(ContractorStatus.ACTIVE);
        c.setBlockReason(null);
        Contractor saved = contractorRepo.save(c);
        audit.log("UNBLOCK", "CONTRACTOR", id,
                "BLOCKED", "ACTIVE", null);
        return ContractorResponse.from(saved);
    }

    // ── ACTIVATE SUBSCRIPTION ─────────────────────────────────────────────
    @Transactional
    public ContractorResponse activateSubscription(Long id, SubscriptionRequest req) {
        Contractor c = findOrThrow(id);

        LocalDate start = LocalDate.parse(req.getStartDate());
        LocalDate expiry = LocalDate.parse(req.getExpiryDate());

        c.setPackagePlan(req.getPlan());
        c.setPackageAmount(req.getAmount());
        c.setSubscriptionStart(start);
        c.setSubscriptionExpiry(expiry);
        if (c.getStatus() == ContractorStatus.SUBSCRIPTION_EXPIRED)
            c.setStatus(ContractorStatus.ACTIVE);

        Contractor saved = contractorRepo.save(c);

        // Save subscription history record
        Subscription sub = new Subscription();
        sub.setContractor(saved);
        sub.setPlan(req.getPlan());
        sub.setAmount(req.getAmount());
        sub.setStartDate(start);
        sub.setExpiryDate(expiry);
        sub.setPaymentReference(req.getPaymentReference());
        sub.setCreatedBy(currentUser());
        subRepo.save(sub);

        audit.log("SUBSCRIPTION_ACTIVATED", "CONTRACTOR", id,
                null, req.getPlan().name() + " till " + expiry, null);

        return ContractorResponse.from(saved);
    }

    // ── GRANT 5-YEAR FREE MEMBERSHIP ──────────────────────────────────────
    @Transactional
    public ContractorResponse grantFreeYearMembership(Long id) {
        Contractor c = findOrThrow(id);
        c.setPackagePlan(PackagePlan.FREE_5YEAR);
        c.setPackageAmount(0);
        c.setSubscriptionStart(LocalDate.now());
        c.setSubscriptionExpiry(LocalDate.now().plusYears(5));
        Contractor saved = contractorRepo.save(c);
        audit.log("FREE_MEMBERSHIP_GRANTED", "CONTRACTOR", id,
                null, "FREE_5YEAR", "5-year free membership granted");
        return ContractorResponse.from(saved);
    }

    // ── SUBSCRIPTION HISTORY ──────────────────────────────────────────────
    public List<Map<String, Object>> getSubscriptionHistory(Long id) {
        return subRepo.findByContractorIdOrderByCreatedAtDesc(id)
                .stream().map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", s.getId());
                    m.put("plan", s.getPlan());
                    m.put("amount", s.getAmount());
                    m.put("startDate", s.getStartDate());
                    m.put("expiry", s.getExpiryDate());
                    m.put("ref", s.getPaymentReference());
                    m.put("createdBy", s.getCreatedBy());
                    m.put("createdAt", s.getCreatedAt());
                    return m;
                }).collect(Collectors.toList());
    }

    // ── STATS ─────────────────────────────────────────────────────────────
    public Map<String, Long> getStats() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("total", contractorRepo.count());
        m.put("active", contractorRepo.countByStatus(ContractorStatus.ACTIVE));
        m.put("blocked", contractorRepo.countByStatus(ContractorStatus.BLOCKED));
        m.put("expired", contractorRepo.countByStatus(ContractorStatus.SUBSCRIPTION_EXPIRED));
        return m;
    }

    // ── helpers ───────────────────────────────────────────────────────────
    private Contractor findOrThrow(Long id) {
        return contractorRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Contractor not found: " + id));
    }

    private String blankNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private void checkFiveYearEligibility(Contractor c) {
        if (c.getTotalFinals() >= 3
                && c.getPackagePlan() != PackagePlan.FREE_5YEAR) {
            c.setPackagePlan(PackagePlan.FREE_5YEAR);
            c.setSubscriptionExpiry(LocalDate.now().plusYears(5));
            contractorRepo.save(c);
            audit.log("FREE_MEMBERSHIP_AUTO", "CONTRACTOR", c.getId(),
                    null, "FREE_5YEAR", "Auto-granted: 3 finals completed");
        }
    }
}