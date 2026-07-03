package com.devops.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "deployments")
@Data
public class Deployment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    @ManyToOne
    @JoinColumn(name = "env_id", nullable = false)
    private Environment environment;
    @ManyToOne
    @JoinColumn(name = "triggered_by")
    private User triggeredBy;
    private LocalDateTime startTime = LocalDateTime.now();
    private LocalDateTime endTime;
    @Enumerated(EnumType.STRING)
    private DeploymentStatus status = DeploymentStatus.PENDING;
    private Integer durationSeconds; // Performance metric
    @Column(length = 5000)
    private String logOutput;

    public enum DeploymentStatus { PENDING, RUNNING, SUCCESS, FAILED }
}