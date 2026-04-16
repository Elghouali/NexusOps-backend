package com.nexusops.backend.modules.marketing.repository;

import com.nexusops.backend.modules.marketing.entity.AdMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdMetricRepository extends JpaRepository<AdMetric, UUID> {
    // Gets the last 30 days of ad data for the React Dashboard
    List<AdMetric> findTop30ByTenantIdAndPlatformOrderByRecordDateDesc(String tenantId, String platform);
}