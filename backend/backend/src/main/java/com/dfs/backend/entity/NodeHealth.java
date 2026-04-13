package com.dfs.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "node_health")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NodeHealth {

    @Id
    private Integer nodeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NodeStatus status;

    private LocalDateTime lastChecked;

    public enum NodeStatus {
        HEALTHY, UNHEALTHY
    }
}