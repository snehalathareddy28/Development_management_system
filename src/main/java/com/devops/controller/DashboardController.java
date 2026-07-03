package com.devops.controller;
import com.devops.entity.Deployment;
import com.devops.entity.Environment;
import com.devops.entity.Project;
import com.devops.entity.User;
import com.devops.service.DeploymentService;
import com.devops.service.MetricsService;
import com.devops.service.ProjectService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final MetricsService metricsService;
    private final ProjectService projectService;
    private final DeploymentService deploymentService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        model.addAttribute("metrics", metricsService.getDashboardMetrics());
        model.addAttribute("projects", projectService.getAllProjects());
        return "dashboard";
    }

    @GetMapping("/projects")
    public String projects(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("projects", projectService.getAllProjects());
        model.addAttribute("user", user);
        return "projects";
    }

    @PostMapping("/projects/create")
    public String createProject(@RequestParam String name, @RequestParam String description, @RequestParam String repoUrl, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        projectService.createProject(name, description, repoUrl, user);
        return "redirect:/projects";
    }

    @PostMapping("/projects/delete/{id}")
    public String deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return "redirect:/projects";
    }

    @GetMapping("/deployments")
    public String deployments(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("projects", projectService.getAllProjects());
        model.addAttribute("deployments", projectService.getAllDeployments());
        return "deployment-history";
    }

    @PostMapping("/deploy/trigger")
    public String triggerDeploy(@RequestParam Long projectId, @RequestParam Long envId, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        Project project = projectService.getProjectById(projectId);
        Environment env = projectService.getEnvironmentById(envId);
        Deployment deployment = deploymentService.triggerDeployment(project, env, user);
        deploymentService.simulateDeployment(deployment.getId()); // fire and forget
        return "redirect:/deployments";
    }

    @GetMapping("/performance")
    public String performance(Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("chartData", metricsService.getChartData());
        model.addAttribute("metrics", metricsService.getDashboardMetrics());
        return "performance";
    }
}