package com.dfs.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "files")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fileId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private Long fileSize;

    @Column(nullable = false)
    private Integer totalChunks;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "fileRecord",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<ChunkRecord> chunks;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}