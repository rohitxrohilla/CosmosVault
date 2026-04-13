package com.dfs.backend.repository;

import com.dfs.backend.entity.ChunkRecord;
import com.dfs.backend.entity.FileRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChunkRepository extends JpaRepository<ChunkRecord, Long> {

    // Get all chunks for a file in correct order
    List<ChunkRecord> findByFileRecordOrderByChunkIndexAsc(FileRecord fileRecord);

    // Check if a chunk with this hash already exists (deduplication)
    Optional<ChunkRecord> findFirstByHash(String hash);

    // Find chunks stored on a specific node
    List<ChunkRecord> findByNodeId(Integer nodeId);

    // Find chunks replicated on a specific node
    List<ChunkRecord> findByReplicaNodeId(Integer replicaNodeId);
}