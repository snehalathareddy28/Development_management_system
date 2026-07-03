package com.devops.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "environments", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"project_id", "env_name"})
})
@Data
public class Environment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // <-- This is the missing field
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false)
    private String envName; // DEV, STAGING, PROD

    @Column(length = 2000)
    private String configJson; // Store as JSON string
}