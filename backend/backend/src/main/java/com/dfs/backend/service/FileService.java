package com.dfs.backend.service;

import com.dfs.backend.entity.FileRecord;
import com.dfs.backend.entity.User;
import com.dfs.backend.repository.FileRepository;
import com.dfs.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final ChunkService chunkService;

    // Get currently logged in user from JWT context
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Upload a file
    public FileRecord uploadFile(MultipartFile file) throws Exception {
        User user = getCurrentUser();

        byte[] fileBytes = file.getBytes();
        int totalChunks = (int) Math.ceil(
                (double) fileBytes.length / (5 * 1024 * 1024));

        // Save file metadata first
        FileRecord fileRecord = new FileRecord();
        fileRecord.setUser(user);
        fileRecord.setFileName(file.getOriginalFilename());
        fileRecord.setFileSize(file.getSize());
        fileRecord.setTotalChunks(totalChunks);
        fileRecord = fileRepository.save(fileRecord);

        // Process and store all chunks
        chunkService.processAndStoreChunks(fileBytes, fileRecord);

        return fileRecord;
    }

    // Download a file
    public byte[] downloadFile(Long fileId) throws Exception {
        User user = getCurrentUser();

        FileRecord fileRecord = fileRepository
                .findByFileIdAndUser(fileId, user)
                .orElseThrow(() ->
                        new RuntimeException("File not found or access denied"));

        return chunkService.reassembleFile(fileRecord);
    }

    // List all files for current user
    public List<FileRecord> listFiles() {
        User user = getCurrentUser();
        return fileRepository.findByUserOrderByCreatedAtDesc(user);
    }

    // Delete a file
    public void deleteFile(Long fileId) {
        User user = getCurrentUser();

        FileRecord fileRecord = fileRepository
                .findByFileIdAndUser(fileId, user)
                .orElseThrow(() ->
                        new RuntimeException("File not found or access denied"));

        chunkService.deleteChunks(fileRecord);
        fileRepository.delete(fileRecord);
    }

    // Get file name for download header
    public String getFileName(Long fileId) {
        User user = getCurrentUser();
        return fileRepository.findByFileIdAndUser(fileId, user)
                .orElseThrow(() -> new RuntimeException("File not found"))
                .getFileName();
    }
}