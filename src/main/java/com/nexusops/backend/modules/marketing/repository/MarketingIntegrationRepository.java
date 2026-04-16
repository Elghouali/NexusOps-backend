package com.nexusops.backend.modules.marketing.repository;

import com.nexusops.backend.modules.marketing.entity.MarketingIntegration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MarketingIntegrationRepository extends JpaRepository<MarketingIntegration, UUID> {
    // Finds a specific client's configuration
    Optional<MarketingIntegration> findByTenantIdAndPlatform(String tenantId, String platform);

    // Finds all active Meta integrations for the Midnight Cron Job
    List<MarketingIntegration> findAllByPlatform(String platform);
}