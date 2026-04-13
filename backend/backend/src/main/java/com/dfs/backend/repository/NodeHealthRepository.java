package com.dfs.backend.repository;

import com.dfs.backend.entity.NodeHealth;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NodeHealthRepository
        extends JpaRepository<NodeHealth, Integer> {
}