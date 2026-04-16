package com.nexusops.backend.modules.telemetry.service;

import com.nexusops.backend.modules.devops.entity.InfrastructureAsset;
import com.nexusops.backend.modules.devops.repository.InfrastructureAssetRepository;
import com.nexusops.backend.modules.telemetry.entity.UptimeRecord;
import com.nexusops.backend.modules.telemetry.repository.UptimeRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TelemetryService {

    @Autowired
    private InfrastructureAssetRepository assetRepository;

    @Autowired
    private UptimeRecordRepository uptimeRecordRepository;

    // Runs automatically every 60,000 milliseconds (1 minute)
    @Scheduled(fixedRate = 60000)
    public void monitorActiveWebsites() {
        // 1. Get all running infrastructure
        List<InfrastructureAsset> activeAssets = assetRepository.findAll().stream()
                .filter(asset -> "RUNNING".equals(asset.getStatus()) && asset.getResourceId() != null)
                .toList();

        if (activeAssets.isEmpty()) return; // Nothing to check yet

        System.out.println("[Telemetry] Initiating radar sweep for " + activeAssets.size() + " assets...");

        // 2. Ping each website
        for (InfrastructureAsset asset : activeAssets) {
            pingWebsite(asset);
        }
    }

    private void pingWebsite(InfrastructureAsset asset) {
        UptimeRecord record = new UptimeRecord();
        record.setAssetId(asset.getId());
        record.setCheckedAt(LocalDateTime.now());

        long startTime = System.currentTimeMillis();

        try {
            // We format the AWS endpoint correctly
            URL url = new URL("http://" + asset.getResourceId());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000); // Give up if it takes longer than 5 seconds

            int responseCode = connection.getResponseCode();
            long endTime = System.currentTimeMillis();

            if (responseCode >= 200 && responseCode < 400) {
                record.setStatus("UP");
                record.setResponseTimeMs(endTime - startTime);
                System.out.println("[Telemetry] " + asset.getResourceId() + " is UP (" + record.getResponseTimeMs() + "ms)");
            } else {
                record.setStatus("DOWN");
                record.setResponseTimeMs(0);
                System.out.println("[Telemetry] WARNING: " + asset.getResourceId() + " returned code " + responseCode);
            }

        } catch (Exception e) {
            record.setStatus("DOWN");
            record.setResponseTimeMs(0);
            System.out.println("[Telemetry] CRITICAL: " + asset.getResourceId() + " is offline!");
        }

        // Save the result to the database
        uptimeRecordRepository.save(record);
    }
}