package com.dfs.backend.controller;

import com.dfs.backend.dto.FileResponse;
import com.dfs.backend.dto.ErrorResponse;
import com.dfs.backend.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    // Upload a file
    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file) {

        // Check if file is empty
        if (file.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(
                            "File is empty. Please select a valid file.",
                            LocalDateTime.now()
                    ));
        }

        try {
            var fileRecord = fileService.uploadFile(file);
            return ResponseEntity.ok(FileResponse.from(fileRecord));

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "Upload failed: " + e.getMessage(),
                            LocalDateTime.now()
                    ));
        }
    }

    // List all files for current user
    @GetMapping
    public ResponseEntity<?> listFiles() {
        try {
            List<FileResponse> files = fileService.listFiles()
                    .stream()
                    .map(FileResponse::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(files);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "Failed to fetch files: " + e.getMessage(),
                            LocalDateTime.now()
                    ));
        }
    }

    // Download a file
    @GetMapping("/{fileId}/download")
    public ResponseEntity<?> download(
            @PathVariable Long fileId) {
        try {
            byte[] fileBytes = fileService.downloadFile(fileId);
            String fileName = fileService.getFileName(fileId);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(fileBytes);

        } catch (RuntimeException e) {
            // File not found or access denied
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            e.getMessage(),
                            LocalDateTime.now()
                    ));

        } catch (Exception e) {
            // All nodes down or decryption failed
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "Download failed: " + e.getMessage(),
                            LocalDateTime.now()
                    ));
        }
    }

    // Delete a file
    @DeleteMapping("/{fileId}")
    public ResponseEntity<?> delete(
            @PathVariable Long fileId) {
        try {
            fileService.deleteFile(fileId);
            return ResponseEntity.ok("File deleted successfully");

        } catch (RuntimeException e) {
            // File not found or access denied
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(
                            e.getMessage(),
                            LocalDateTime.now()
                    ));

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "Delete failed: " + e.getMessage(),
                            LocalDateTime.now()
                    ));
        }
    }
}