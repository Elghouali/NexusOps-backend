package com.nexusops.backend.modules.telemetry.repository;

import com.nexusops.backend.modules.telemetry.entity.UptimeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UptimeRecordRepository extends JpaRepository<UptimeRecord, UUID> {
    // Allows the frontend to get the last 50 pings for a specific website
    List<UptimeRecord> findTop50ByAssetIdOrderByCheckedAtDesc(UUID assetId);
}
