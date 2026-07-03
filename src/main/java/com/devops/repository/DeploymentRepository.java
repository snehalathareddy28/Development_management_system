package com.devops.repository;

import com.devops.entity.Deployment;
import com.devops.entity.Project;   // <-- ADD THIS IMPORT
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DeploymentRepository extends JpaRepository<Deployment, Long> {
    List<Deployment> findByProjectOrderByStartTimeDesc(Project project);
    List<Deployment> findAllByOrderByStartTimeDesc();

    @Query("SELECT COUNT(d) FROM Deployment d WHERE d.status = 'SUCCESS'")
    long countSuccess();

    @Query("SELECT COUNT(d) FROM Deployment d")
    long countTotal();

    @Query("SELECT AVG(d.durationSeconds) FROM Deployment d WHERE d.status = 'SUCCESS'")
    Double averageDuration();

    @Query("SELECT d.status, COUNT(d) FROM Deployment d WHERE d.startTime >= :since GROUP BY d.status")
    List<Object[]> countStatusesSince(@Param("since") LocalDateTime since);
}