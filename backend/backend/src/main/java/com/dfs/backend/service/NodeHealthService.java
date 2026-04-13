package com.dfs.backend.service;

import com.dfs.backend.entity.NodeHealth;
import com.dfs.backend.entity.NodeHealth.NodeStatus;
import com.dfs.backend.entity.ChunkRecord;
import com.dfs.backend.repository.ChunkRepository;
import com.dfs.backend.repository.NodeHealthRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NodeHealthService {

    private final NodeHealthRepository nodeHealthRepository;
    private final ChunkRepository chunkRepository;
    private final MinioService minioService;

    // Initialize health records for all 3 nodes
    // Called once on startup
    public void initializeNodes() {
        for (int i = 0; i < 3; i++) {
            if (!nodeHealthRepository.existsById(i)) {
                NodeHealth node = new NodeHealth();
                node.setNodeId(i);
                node.setStatus(NodeStatus.HEALTHY);
                node.setLastChecked(LocalDateTime.now());
                nodeHealthRepository.save(node);
                log.info("Initialized node {} health record", i);
            }
        }
    }

    // Check all 3 nodes and update their status
    public void checkAllNodes() {
        for (int i = 0; i < 3; i++) {
            checkNode(i);
        }
    }

    // Check a single node and update status
    private void checkNode(int nodeId) {
        boolean healthy = minioService.isNodeHealthy(nodeId);
        NodeStatus newStatus = healthy
                ? NodeStatus.HEALTHY
                : NodeStatus.UNHEALTHY;

        NodeHealth nodeHealth = nodeHealthRepository
                .findById(nodeId)
                .orElse(new NodeHealth(nodeId, NodeStatus.HEALTHY, null));

        NodeStatus previousStatus = nodeHealth.getStatus();
        nodeHealth.setStatus(newStatus);
        nodeHealth.setLastChecked(LocalDateTime.now());
        nodeHealthRepository.save(nodeHealth);

        if (previousStatus != newStatus) {
            log.warn("Node {} status changed: {} → {}",
                    nodeId, previousStatus, newStatus);
        } else {
            log.info("Node {} is {}", nodeId, newStatus);
        }
    }

    // Re-replicate all chunks from a failed node to healthy nodes
    public void healFailedNodes() {
        List<NodeHealth> allNodes = nodeHealthRepository.findAll();

        for (NodeHealth node : allNodes) {
            if (node.getStatus() == NodeStatus.UNHEALTHY) {
                log.warn("Node {} is UNHEALTHY — starting re-replication...",
                        node.getNodeId());
                replicateFromFailedNode(node.getNodeId());
            }
        }
    }

    private void replicateFromFailedNode(int failedNodeId) {
        // Find healthy nodes
        List<Integer> healthyNodes = nodeHealthRepository.findAll()
                .stream()
                .filter(n -> n.getStatus() == NodeStatus.HEALTHY)
                .map(NodeHealth::getNodeId)
                .toList();

        if (healthyNodes.isEmpty()) {
            log.error("No healthy nodes available! Cannot re-replicate.");
            return;
        }

        // Find all chunks where PRIMARY node is the failed node
        List<ChunkRecord> primaryChunks =
                chunkRepository.findByNodeId(failedNodeId);

        for (ChunkRecord chunk : primaryChunks) {
            try {
                // Fetch from replica (it should be healthy)
                byte[] data = minioService.downloadChunk(
                        chunk.getReplicaNodeId(), chunk.getHash());

                // Find a healthy node that is NOT the current replica
                int newNodeId = healthyNodes.stream()
                        .filter(n -> !n.equals(chunk.getReplicaNodeId()))
                        .findFirst()
                        .orElse(chunk.getReplicaNodeId());

                // Upload to new healthy node
                minioService.uploadChunk(newNodeId,
                        chunk.getHash(), data);

                // Update metadata
                chunk.setNodeId(newNodeId);
                chunkRepository.save(chunk);

                log.info("Re-replicated chunk {} from node {} to node {}",
                        chunk.getHash(), failedNodeId, newNodeId);

            } catch (Exception e) {
                log.error("Failed to re-replicate chunk {}: {}",
                        chunk.getHash(), e.getMessage());
            }
        }

        // Find all chunks where REPLICA node is the failed node
        List<ChunkRecord> replicaChunks =
                chunkRepository.findByReplicaNodeId(failedNodeId);

        for (ChunkRecord chunk : replicaChunks) {
            try {
                // Fetch from primary (should be healthy)
                byte[] data = minioService.downloadChunk(
                        chunk.getNodeId(), chunk.getHash());

                // Find a healthy node that is NOT the current primary
                int newReplicaId = healthyNodes.stream()
                        .filter(n -> !n.equals(chunk.getNodeId()))
                        .findFirst()
                        .orElse(chunk.getNodeId());

                // Upload to new replica node
                minioService.uploadChunk(newReplicaId,
                        chunk.getHash(), data);

                // Update metadata
                chunk.setReplicaNodeId(newReplicaId);
                chunkRepository.save(chunk);

                log.info("Re-replicated replica chunk {} to node {}",
                        chunk.getHash(), newReplicaId);

            } catch (Exception e) {
                log.error("Failed to re-replicate replica chunk {}: {}",
                        chunk.getHash(), e.getMessage());
            }
        }
    }

    // Get all node health statuses (for dashboard)
    public List<NodeHealth> getAllNodeHealth() {
        return nodeHealthRepository.findAll();
    }
}