package com.nexusops.backend.modules.marketing.controller;

import com.nexusops.backend.modules.marketing.entity.AdMetric;
import com.nexusops.backend.modules.marketing.entity.MarketingIntegration;
import com.nexusops.backend.modules.marketing.repository.AdMetricRepository;
import com.nexusops.backend.modules.marketing.repository.MarketingIntegrationRepository;
import com.nexusops.backend.modules.marketing.service.MetaGraphApiService;
import com.nexusops.backend.security.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/marketing")
public class MarketingController {

    @Autowired
    private MarketingIntegrationRepository integrationRepository;

    @Autowired
    private AdMetricRepository metricRepository;

    @Autowired
    private MetaGraphApiService metaApiService;

    // A simple DTO (Data Transfer Object) for receiving keys from React
    public record MetaConfigRequest(String adAccountId, String accessToken) {}

    /**
     * Endpoint 1: React uses this when a user pastes their Meta API Keys into the settings.
     */
    @PostMapping("/meta/config")
    public ResponseEntity<String> saveMetaConfig(@RequestBody MetaConfigRequest request) {
        String currentTenant = TenantContext.getCurrentTenant();

        // Check if they already have an integration, if so update it, otherwise create new
        MarketingIntegration integration = integrationRepository
                .findByTenantIdAndPlatform(currentTenant, "META")
                .orElse(new MarketingIntegration());

        integration.setTenantId(currentTenant);
        integration.setPlatform("META");
        integration.setAdAccountId(request.adAccountId());
        integration.setAccessToken(request.accessToken());

        integrationRepository.save(integration);
        return ResponseEntity.ok("Meta configuration saved successfully.");
    }

    /**
     * Endpoint 2: React uses this to populate the Data Visualization Charts on the Dashboard.
     */
    @GetMapping("/meta/metrics")
    public ResponseEntity<List<AdMetric>> getMetaMetrics() {
        String currentTenant = TenantContext.getCurrentTenant();
        List<AdMetric> last30Days = metricRepository.findTop30ByTenantIdAndPlatformOrderByRecordDateDesc(currentTenant, "META");
        return ResponseEntity.ok(last30Days);
    }

    /**
     * Endpoint 3: A manual "Sync Now" button for the frontend.
     */
    @PostMapping("/meta/sync")
    public ResponseEntity<String> manualSync() {
        String currentTenant = TenantContext.getCurrentTenant();
        Optional<MarketingIntegration> config = integrationRepository.findByTenantIdAndPlatform(currentTenant, "META");

        if (config.isEmpty()) {
            return ResponseEntity.badRequest().body("No Meta configuration found for this tenant.");
        }

        // Trigger the service we built earlier
        metaApiService.fetchDailyMetrics(config.get().getAdAccountId(), config.get().getAccessToken());
        return ResponseEntity.ok("Data sync initiated.");
    }
}