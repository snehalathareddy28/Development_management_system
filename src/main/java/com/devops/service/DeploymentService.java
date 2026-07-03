package com.devops.service;

import com.devops.entity.Deployment;
import com.devops.entity.Environment;
import com.devops.entity.Project;
import com.devops.entity.User;
import com.devops.repository.DeploymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeploymentService {
    private final DeploymentRepository deploymentRepository;

    @Transactional
    public Deployment triggerDeployment(Project project, Environment env, User triggeredBy) {
        Deployment deployment = new Deployment();
        deployment.setProject(project);
        deployment.setEnvironment(env);
        deployment.setTriggeredBy(triggeredBy);
        deployment.setStatus(Deployment.DeploymentStatus.PENDING);
        deployment.setStartTime(LocalDateTime.now());
        deployment.setLogOutput("Initializing deployment...\n");
        return deploymentRepository.save(deployment);
    }

    @Async
    @Transactional
    public CompletableFuture<Void> simulateDeployment(Long deploymentId) {
        Deployment deployment = deploymentRepository.findById(deploymentId).orElseThrow();
        try {
            // Update status to RUNNING
            deployment.setStatus(Deployment.DeploymentStatus.RUNNING);
            deployment.setLogOutput(deployment.getLogOutput() + "Status: RUNNING\n");
            deploymentRepository.save(deployment);

            // Simulate steps
            String[] steps = {"Checking out code...", "Compiling...", "Running tests...", "Building package...", "Deploying to server..."};
            for (String step : steps) {
                Thread.sleep(1500 + (int)(Math.random() * 1000)); // 1.5 to 2.5 sec
                deployment.setLogOutput(deployment.getLogOutput() + "✓ " + step + " DONE\n");
                deploymentRepository.save(deployment);
            }

            // Simulate random failure (10% chance)
            if (Math.random() < 0.1) {
                throw new RuntimeException("Deployment failed due to port conflict!");
            }

            // Success
            deployment.setStatus(Deployment.DeploymentStatus.SUCCESS);
            deployment.setLogOutput(deployment.getLogOutput() + "✅ DEPLOYMENT SUCCESSFUL!\n");

        } catch (Exception e) {
            deployment.setStatus(Deployment.DeploymentStatus.FAILED);
            deployment.setLogOutput(deployment.getLogOutput() + "❌ ERROR: " + e.getMessage() + "\n");
            log.error("Deployment {} failed", deploymentId, e);
        } finally {
            deployment.setEndTime(LocalDateTime.now());
            if (deployment.getStartTime() != null && deployment.getEndTime() != null) {
                deployment.setDurationSeconds((int) java.time.Duration.between(deployment.getStartTime(), deployment.getEndTime()).getSeconds());
            }
            deploymentRepository.save(deployment);
        }
        return CompletableFuture.completedFuture(null);
    }
}