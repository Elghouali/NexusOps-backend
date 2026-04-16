package com.nexusops.backend.modules.marketing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "ad_metrics")
@Data
public class AdMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "platform")
    private String platform; // "META"

    @Column(name = "campaign_name")
    private String campaignName;

    @Column(name = "record_date")
    private LocalDate recordDate; // The day these stats occurred

    private double spendAmount;
    private int clicks;
    private int impressions;
}