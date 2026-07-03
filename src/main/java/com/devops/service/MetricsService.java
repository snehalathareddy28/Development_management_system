package com.devops.service;

import com.devops.repository.DeploymentRepository;
import com.devops.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MetricsService {
    private final DeploymentRepository deploymentRepository;
    private final ProjectRepository projectRepository;

    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        long totalProjects = projectRepository.count();
        long totalDeployments = deploymentRepository.countTotal();
        long successCount = deploymentRepository.countSuccess();
        double successRate = totalDeployments == 0 ? 0 : (double) successCount / totalDeployments * 100;
        Double avgDuration = deploymentRepository.averageDuration();

        metrics.put("totalProjects", totalProjects);
        metrics.put("totalDeployments", totalDeployments);
        metrics.put("successRate", String.format("%.1f", successRate));
        metrics.put("avgDuration", avgDuration == null ? "0" : String.format("%.1f", avgDuration));
        return metrics;
    }

    public Map<String, Object> getChartData() {
        Map<String, Object> chartData = new HashMap<>();
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<Object[]> results = deploymentRepository.countStatusesSince(sevenDaysAgo);

        // Safe defaults
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        long total = 0;

        if (results != null && !results.isEmpty()) {
            Map<String, Long> statusCounts = new LinkedHashMap<>();
            for (Object[] row : results) {
                String status = row[0].toString();
                Long count = (Long) row[1];
                statusCounts.put(status, count);
                total += count;
            }
            labels.addAll(statusCounts.keySet());
            values.addAll(statusCounts.values());
        }

        chartData.put("labels", labels);
        chartData.put("values", values);
        chartData.put("total", total);
        return chartData;
    }
}