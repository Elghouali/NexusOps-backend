package com.nexusops.backend.modules.devops.repository;

import com.nexusops.backend.modules.devops.entity.InfrastructureAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface InfrastructureAssetRepository extends JpaRepository<InfrastructureAsset, UUID> {
    // Free database saves from Spring Boot!
}
