package com.dfs.backend.scheduler;

import com.dfs.backend.service.NodeHealthService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NodeHealthScheduler {

    private final NodeHealthService nodeHealthService;

    // Run once when Spring Boot starts
    @PostConstruct
    public void init() {
        nodeHealthService.initializeNodes();
        log.info("Node health records initialized");
    }

    // Run every 60 seconds
    @Scheduled(fixedDelay = 60000)
    public void runHealthCheck() {
        log.info("=== Running node health check ===");

        // Step 1: Check all nodes
        nodeHealthService.checkAllNodes();

        // Step 2: Heal any failed nodes
        nodeHealthService.healFailedNodes();

        log.info("=== Health check complete ===");
    }
}