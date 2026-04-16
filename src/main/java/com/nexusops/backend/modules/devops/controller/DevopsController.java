package com.nexusops.backend.modules.devops.controller;

import com.nexusops.backend.modules.devops.entity.InfrastructureAsset;
import com.nexusops.backend.modules.devops.repository.InfrastructureAssetRepository;
import com.nexusops.backend.modules.devops.service.TerraformService;
import com.nexusops.backend.security.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devops")
public class DevopsController {

    @Autowired
    private TerraformService terraformService;

    @Autowired
    private InfrastructureAssetRepository assetRepository;

    public record ProvisionRequest(String projectName, UUID projectId) {}

    @GetMapping("/assets")
    public List<InfrastructureAsset> getAssets() {
        return assetRepository.findAll();
    }

    @PostMapping("/provision/site")
    public InfrastructureAsset provisionStaticSite(@RequestBody ProvisionRequest request) {
        String tenantId = TenantContext.getCurrentTenant();
        String extractedUrl = terraformService.provisionAwsStaticSite(tenantId, request.projectName());

        InfrastructureAsset asset = new InfrastructureAsset();
        asset.setTenantId(tenantId);
        asset.setProjectId(request.projectId());
        asset.setProvider("AWS");
        asset.setResourceType("S3_STATIC_SITE");
        asset.setResourceId(extractedUrl);
        asset.setStatus("RUNNING");

        return assetRepository.save(asset);
    }
}