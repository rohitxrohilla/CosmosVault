package com.dfs.backend.dto;

import com.dfs.backend.entity.FileRecord;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileResponse {
    private Long fileId;
    private String fileName;
    private Long fileSize;
    private Integer totalChunks;
    private LocalDateTime createdAt;

    // Convert entity to DTO
    public static FileResponse from(FileRecord f) {
        FileResponse dto = new FileResponse();
        dto.setFileId(f.getFileId());
        dto.setFileName(f.getFileName());
        dto.setFileSize(f.getFileSize());
        dto.setTotalChunks(f.getTotalChunks());
        dto.setCreatedAt(f.getCreatedAt());
        return dto;
    }
}