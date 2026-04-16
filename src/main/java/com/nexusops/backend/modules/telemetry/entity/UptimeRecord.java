package com.nexusops.backend.modules.telemetry.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "uptime_records")
@Data
public class UptimeRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "asset_id", nullable = false)
    private UUID assetId; // Links to the AWS S3 URL

    private LocalDateTime checkedAt;

    private String status; // "UP" or "DOWN"

    private long responseTimeMs; // How fast the site loaded
}
