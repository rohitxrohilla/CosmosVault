package com.dfs.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "chunks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChunkRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chunkId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private FileRecord fileRecord;

    // Position of chunk in the file (0, 1, 2...)
    @Column(nullable = false)
    private Integer chunkIndex;

    // SHA-256 hash of this chunk
    @Column(nullable = false, length = 64)
    private String hash;

    // Primary MinIO node (0, 1 or 2)
    @Column(nullable = false)
    private Integer nodeId;

    // Replica MinIO node
    @Column(nullable = false)
    private Integer replicaNodeId;

    // AES initialization vector (base64)
    @Column(nullable = false)
    private String iv;

    @Column(nullable = false)
    private Integer size;
}