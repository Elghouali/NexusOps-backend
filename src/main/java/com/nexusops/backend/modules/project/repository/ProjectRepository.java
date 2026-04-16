package com.nexusops.backend.modules.project.repository;

import com.nexusops.backend.modules.project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    // We don't even need to write custom SQL.
    // JpaRepository + our TenantIdentifierResolver handles it all!
    List<Project> findByTenantId(String tenantId);
}