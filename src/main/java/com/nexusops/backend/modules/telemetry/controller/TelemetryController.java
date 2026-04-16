package com.nexusops.backend.modules.telemetry.controller;

import com.nexusops.backend.modules.telemetry.entity.UptimeRecord;
import com.nexusops.backend.modules.telemetry.repository.UptimeRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    @Autowired
    private UptimeRecordRepository uptimeRecordRepository;

    @GetMapping("/asset/{assetId}")
    public List<UptimeRecord> getAssetTelemetry(@PathVariable UUID assetId) {
        return uptimeRecordRepository.findTop50ByAssetIdOrderByCheckedAtDesc(assetId);
    }
}