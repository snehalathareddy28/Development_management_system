package com.devops.controller;

import com.devops.entity.Deployment;
import com.devops.service.DeploymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class DeploymentController {
    private final DeploymentService deploymentService;

    public DeploymentController(DeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    @GetMapping("/deploy")
    public String deployPage(Model model) {
        model.addAttribute("deployment", new Deployment());
        return "deploy";
    }

    @PostMapping("/deploy")
    public String deploy(Deployment deployment) {
        return "redirect:/deployment-history";
    }
}
