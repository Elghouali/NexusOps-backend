package com.nexusops.backend.modules.devops.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.UUID;

@Entity
@Table(name = "infrastructure_assets")
@Data
public class InfrastructureAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "project_id")
    private UUID projectId;

    private String provider; // e.g., "AWS", "AZURE"

    @Column(name = "resource_type")
    private String resourceType; // e.g., "S3_BUCKET"

    @Column(name = "resource_id")
    private String resourceId; // The actual ID from the cloud provider

    private String status; // "PROVISIONING", "RUNNING", "FAILED"
}