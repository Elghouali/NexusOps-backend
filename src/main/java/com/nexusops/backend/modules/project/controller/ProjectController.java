package com.nexusops.backend.modules.project.controller;

import com.nexusops.backend.modules.project.entity.Project;
import com.nexusops.backend.modules.project.repository.ProjectRepository;
import com.nexusops.backend.security.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectRepository projectRepository;

    @GetMapping
    public List<Project> getAllProjects() {
        return projectRepository.findByTenantId(TenantContext.getCurrentTenant());
    }

    // THE NEW CREATION ENDPOINT
    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {
        // Securely assign the project to whoever is currently logged in
        project.setTenantId(TenantContext.getCurrentTenant());

        // Save to PostgreSQL
        Project savedProject = projectRepository.save(project);

        return ResponseEntity.ok(savedProject);
    }
}