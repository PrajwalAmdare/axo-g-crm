package com.axog.crm.scheduler;

import com.axog.crm.entity.Lead;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.service.WhatsAppService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReminderScheduler.class);

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private WhatsAppService whatsAppService;

    // Run every day at 10:00 AM
    @Scheduled(cron = "0 0 10 * * ?")
    public void sendFollowUpReminders() {
        log.info("[Scheduler] Starting daily WhatsApp follow-up reminders...");
        
        LocalDate now = LocalDate.now();
        List<Lead> leads = leadRepo.findByFollowUpDate(now);
        
        int count = 0;
        for (Lead lead : leads) {
            try {
                whatsAppService.sendFollowUpReminder(lead);
                count++;
            } catch (Exception e) {
                log.error("[Scheduler] Failed to send reminder for lead #{}: {}", lead.getId(), e.getMessage());
            }
        }
        
        log.info("[Scheduler] Sent {} follow-up reminders.", count);
    }
}
