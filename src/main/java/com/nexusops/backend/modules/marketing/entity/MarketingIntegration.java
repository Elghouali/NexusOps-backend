package com.nexusops.backend.modules.marketing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "marketing_integrations")
@Data
public class MarketingIntegration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId; // e.g., "client-alpha"

    @Column(name = "platform", nullable = false)
    private String platform; // e.g., "META", "LINKEDIN"

    @Column(name = "ad_account_id")
    private String adAccountId; // The specific Meta Ad Account ID

    @Column(name = "access_token", length = 1024)
    private String accessToken; // The OAuth token (should be encrypted in a real enterprise app!)

    @Column(name = "token_expires_at")
    private LocalDateTime tokenExpiresAt;
}