package com.axog.crm.scheduler;

import com.axog.crm.service.LeadAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LeadExpiryScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(LeadExpiryScheduler.class);

    @Autowired
    private LeadAssignmentService assignmentService;

    // Runs every 30 minutes
    @Scheduled(cron = "0 */30 * * * *")
    public void expireStaleAssignments() {
        try {
            int count = assignmentService.expireOldAssignments();
            if (count > 0) {
                log.info("[Expiry Scheduler] Expired {} assignment(s) " +
                         "and returned leads to UNASSIGNED", count);
            }
        } catch (Exception e) {
            log.error("[Expiry Scheduler] Error during expiry run", e);
        }
    }
}
