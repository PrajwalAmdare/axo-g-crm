package com.axog.crm.scheduler;

import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.service.AuditLogService;
import com.axog.crm.service.PushNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class SubscriptionExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionExpiryScheduler.class);

    @Autowired
    private ContractorRepository contractorRepo;
    @Autowired
    private AuditLogService audit;
    @Autowired
    private PushNotificationService pushService;

    // ── Daily at 12:00 AM ─────────────────────────────────────────────────
    @Scheduled(cron = "0 0 0 * * *")
    @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    @Transactional
    public void checkSubscriptions() {
        LocalDate today = LocalDate.now();
        log.info("[Sub Expiry] Running daily subscription check for {}",
                today);

        // Fetch all active contractors with an expiry date
        List<Contractor> contractors = contractorRepo.findAll();

        int markedExpired = 0;
        int warningsSent = 0;

        for (Contractor c : contractors) {
            // Skip FREE_5YEAR — never expires
            if (c.getPackagePlan() == PackagePlan.FREE_5YEAR)
                continue;

            // Skip already blocked/deactivated
            if (c.getStatus() == ContractorStatus.DEACTIVATED)
                continue;

            if (c.getSubscriptionExpiry() == null)
                continue;

            LocalDate expiry = c.getSubscriptionExpiry();

            // ── Mark expired ────────────────────────────────────────────
            if (expiry.isBefore(today)
                    && c.getStatus() == ContractorStatus.ACTIVE) {

                c.setStatus(ContractorStatus.SUBSCRIPTION_EXPIRED);
                contractorRepo.save(c);

                audit.log("SUBSCRIPTION_EXPIRED", "CONTRACTOR",
                        c.getId(),
                        "ACTIVE", "SUBSCRIPTION_EXPIRED",
                        "Auto-expired on " + today);

                // Push notification
                try {
                    pushService.notifySubscriptionExpiring(c, 0);
                } catch (Exception e) {
                    log.warn("[Sub Expiry] Push failed for {}: {}",
                            c.getId(), e.getMessage());
                }

                log.info("[Sub Expiry] Marked expired: contractor #{} ({})",
                        c.getId(), c.getContractorName());
                markedExpired++;
            }

            // ── Re-activate if renewed ───────────────────────────────────
            if (!expiry.isBefore(today)
                    && c.getStatus() == ContractorStatus.SUBSCRIPTION_EXPIRED) {

                c.setStatus(ContractorStatus.ACTIVE);
                contractorRepo.save(c);

                audit.log("SUBSCRIPTION_RENEWED", "CONTRACTOR",
                        c.getId(),
                        "SUBSCRIPTION_EXPIRED", "ACTIVE",
                        "Subscription renewed, expiry: " + expiry);

                log.info("[Sub Expiry] Re-activated contractor #{} ({})",
                        c.getId(), c.getContractorName());
            }

            // ── Send 7-day warning ───────────────────────────────────────
            if (expiry.equals(today.plusDays(7))
                    && c.getStatus() == ContractorStatus.ACTIVE) {
                try {
                    pushService.notifySubscriptionExpiring(c, 7);
                    warningsSent++;
                    log.info("[Sub Expiry] 7-day warning sent to #{}",
                            c.getId());
                } catch (Exception e) {
                    log.warn("[Sub Expiry] Warning push failed for {}: {}",
                            c.getId(), e.getMessage());
                }
            }

            // ── Send 3-day warning ───────────────────────────────────────
            if (expiry.equals(today.plusDays(3))
                    && c.getStatus() == ContractorStatus.ACTIVE) {
                try {
                    pushService.notifySubscriptionExpiring(c, 3);
                    warningsSent++;
                    log.info("[Sub Expiry] 3-day warning sent to #{}",
                            c.getId());
                } catch (Exception e) {
                    log.warn("[Sub Expiry] Warning push failed for {}: {}",
                            c.getId(), e.getMessage());
                }
            }
        }

        log.info("[Sub Expiry] Done. Expired: {}, Warnings sent: {}",
                markedExpired, warningsSent);
    }
}
