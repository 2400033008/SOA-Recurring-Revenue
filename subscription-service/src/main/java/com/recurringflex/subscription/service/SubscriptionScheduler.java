package com.recurringflex.subscription.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled background task to continuously track subscription status and expiry.
 * Complies with requirement: "Develop subscription activation and renewal logic, Track subscription status and expiry"
 */
@Component
public class SubscriptionScheduler {

    @Autowired
    private SubscriptionService subscriptionService;

    // Runs automatically according to configured cron (default: every 60 seconds)
    @Scheduled(cron = "${subscription.expiry.cron:0 * * * * *}")
    public void scanAndHandleExpirations() {
        int handled = subscriptionService.checkAndExpirePastDueSubscriptions();
        if (handled > 0) {
            System.out.println("[RecurringFlex Lifecycle Engine] Processed " + handled + " expired / renewed subscriptions.");
        }
    }
}
