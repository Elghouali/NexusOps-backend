package com.nexusops.backend.modules.marketing.service;

import com.nexusops.backend.modules.marketing.entity.MarketingIntegration;
import com.nexusops.backend.modules.marketing.repository.MarketingIntegrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarketingCronWorker {

    @Autowired
    private MarketingIntegrationRepository integrationRepository;

    @Autowired
    private MetaGraphApiService metaApiService;

    /**
     * The Cron Expression "0 0 2 * * ?" means:
     * Run at exactly 2:00 AM, every single day.
     * We run at 2 AM instead of midnight because the Meta Graph API
     * often takes an hour or two to finalize the previous day's ad spend.
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void executeNightlyDataSync() {
        System.out.println("[Marketing Cron] Waking up for nightly Meta Ads sync...");

        // 1. Grab every single active client that has connected Facebook Ads
        List<MarketingIntegration> activeMetaClients = integrationRepository.findAllByPlatform("META");

        if (activeMetaClients.isEmpty()) {
            System.out.println("[Marketing Cron] No active Meta integrations found. Going back to sleep.");
            return;
        }

        // 2. Loop through them and pull their data
        for (MarketingIntegration clientConfig : activeMetaClients) {
            try {
                System.out.println("[Marketing Cron] Syncing data for Tenant: " + clientConfig.getTenantId());

                // Call the Meta API
                metaApiService.fetchDailyMetrics(clientConfig.getAdAccountId(), clientConfig.getAccessToken());

                // Add a small 1-second pause between clients so we don't get blocked by Meta's rate limits
                Thread.sleep(1000);

            } catch (Exception e) {
                // If one client's token is expired, log it, but KEEP GOING to the next client
                System.err.println("[Marketing Cron] ERROR syncing tenant " + clientConfig.getTenantId() + ": " + e.getMessage());
            }
        }

        System.out.println("[Marketing Cron] Nightly sync complete.");
    }
}