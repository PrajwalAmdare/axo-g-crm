package com.axog.crm.scheduler;

import com.axog.crm.entity.Lead;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.WhatsAppService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class WhatsAppReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppReminderScheduler.class);

    @Autowired
    private LeadRepository leadRepo;
    @Autowired
    private ContractorRepository contractorRepo;
    @Autowired
    private WhatsAppService whatsApp;

    // ── Long-term leads: send monthly reminder ────────────────────────────
    // Runs on the 1st of every month at 10:00 AM
    @Scheduled(cron = "0 0 10 1 * *")
    public void sendLongTermReminders() {
        log.info("[WA Scheduler] Running long-term lead reminder job...");

        LocalDate now = LocalDate.now();

        leadRepo.findAll().stream()
                .filter(l -> l.getStatus() == LeadStatus.HOT
                        && l.getMobile() != null
                        && l.getFollowUpDate() != null
                        && l.getFollowUpDate().getYear() == now.getYear()
                        && l.getFollowUpDate().getMonthValue() == now.getMonthValue())
                .forEach(lead -> {
                    try {
                        whatsApp.sendLongTermReminder(lead);
                        log.info("[WA] Sent long-term reminder for lead #{}",
                                lead.getId());
                    } catch (Exception e) {
                        log.error("[WA] Failed for lead #{}: {}",
                                lead.getId(), e.getMessage());
                    }
                });
    }

    // ── Follow-up reminders: leads with today as follow-up date ──────────
    // Runs every day at 9:00 AM
    @Scheduled(cron = "0 0 9 * * *")
    public void sendFollowUpReminders() {
        log.info("[WA Scheduler] Running follow-up reminder job...");
        LocalDate now = LocalDate.now();

        leadRepo.findAll().stream()
                .filter(l -> l.getFollowUpDate() != null
                        && l.getFollowUpDate().equals(now)
                        && l.getStatus() != LeadStatus.CANCELLED
                        && l.getStatus() != LeadStatus.NOT_INTERESTED
                        && l.getMobile() != null)
                .forEach(lead -> {
                    try {
                        whatsApp.sendFollowUpReminder(lead);
                    } catch (Exception e) {
                        log.error("[WA] Follow-up reminder failed for lead #{}: {}",
                                lead.getId(), e.getMessage());
                    }
                });
    }

    // ── Contractor subscription expiry warning: 7 days before ────────────
    // Runs every day at 11:00 AM
    @Scheduled(cron = "0 0 11 * * *")
    public void sendSubscriptionExpiryWarnings() {
        log.info("[WA Scheduler] Running subscription expiry warning job...");
        LocalDate warningDate = LocalDate.now().plusDays(7);

        contractorRepo.findAll().stream()
                .filter(c -> c.getSubscriptionExpiry() != null
                        && c.getSubscriptionExpiry().equals(warningDate)
                        && c.getMobile() != null)
                .forEach(c -> {
                    try {
                        whatsApp.sendSubscriptionReminder(
                                c.getMobile(),
                                c.getContractorName(),
                                c.getSubscriptionExpiry().toString());
                        log.info("[WA] Sub expiry warning sent to contractor #{}",
                                c.getId());
                    } catch (Exception e) {
                        log.error("[WA] Sub warning failed for contractor #{}: {}",
                                c.getId(), e.getMessage());
                    }
                });
    }
}
