package com.dfs.backend.repository;

import com.dfs.backend.entity.FileRecord;
import com.dfs.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileRecord, Long> {

    // Get all files for a specific user
    List<FileRecord> findByUserOrderByCreatedAtDesc(User user);

    // Find a specific file owned by a specific user
    Optional<FileRecord> findByFileIdAndUser(Long fileId, User user);
}