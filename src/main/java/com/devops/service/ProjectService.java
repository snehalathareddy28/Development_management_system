package com.devops.service;

import com.devops.entity.*;
import com.devops.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final EnvironmentRepository environmentRepository;
    private final DeploymentRepository deploymentRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
    }

    @Transactional
    public Project createProject(String name, String description, String repoUrl, User owner) {
        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setRepoUrl(repoUrl);
        project.setOwner(owner);
        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    public Environment getEnvironmentById(Long id) {
        return environmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Environment not found"));
    }

    public List<Deployment> getAllDeployments() {
        return deploymentRepository.findAllByOrderByStartTimeDesc();
    }

    // Additional helper methods if needed
    public List<Environment> getEnvironmentsForProject(Long projectId) {
        Project project = getProjectById(projectId);
        return project.getEnvironments();
    }
}