package com.dfs.backend.controller;

import com.dfs.backend.entity.NodeHealth;
import com.dfs.backend.service.NodeHealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nodes")
@RequiredArgsConstructor
public class NodeController {

    private final NodeHealthService nodeHealthService;

    // Get health status of all 3 nodes
    @GetMapping("/health")
    public ResponseEntity<List<NodeHealth>> getHealth() {
        return ResponseEntity.ok(
                nodeHealthService.getAllNodeHealth());
    }

    // Manually trigger a health check (useful for testing)
    @PostMapping("/health/check")
    public ResponseEntity<String> triggerCheck() {
        nodeHealthService.checkAllNodes();
        nodeHealthService.healFailedNodes();
        return ResponseEntity.ok("Health check triggered");
    }
    // Quick ping to check if Spring Boot is running
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Server is running");
    }
}