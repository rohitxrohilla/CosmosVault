package com.dfs.backend.service;

import com.dfs.backend.entity.ChunkRecord;
import com.dfs.backend.entity.FileRecord;
import com.dfs.backend.repository.ChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChunkService {

    private final ChunkRepository chunkRepository;
    private final MinioService minioService;
    private final EncryptionService encryptionService;

    private static final int CHUNK_SIZE = 5 * 1024 * 1024; // 5MB

    // Split file into chunks, hash, encrypt, distribute, replicate
    public void processAndStoreChunks(byte[] fileBytes,
                                      FileRecord fileRecord) throws Exception {
        int totalChunks = (int) Math.ceil(
                (double) fileBytes.length / CHUNK_SIZE);
        int chunkIndex = 0;

        for (int start = 0; start < fileBytes.length; start += CHUNK_SIZE) {
            // Extract chunk
            byte[] chunk = Arrays.copyOfRange(
                    fileBytes, start,
                    Math.min(start + CHUNK_SIZE, fileBytes.length)
            );

            // SHA-256 hash
            String hash = sha256(chunk);

            // Decide which node gets this chunk
            int nodeId = Math.abs(hash.hashCode()) % 3;
            int replicaNodeId = (nodeId + 1) % 3;

            // Check deduplication — skip storing if hash exists
            boolean alreadyExists =
                    chunkRepository.findFirstByHash(hash).isPresent();

            if (!alreadyExists) {
                // Encrypt chunk
                byte[] encryptedChunk = encryptionService.encrypt(chunk);

                // Store on primary node
                minioService.uploadChunk(nodeId, hash, encryptedChunk);

                // Store on replica node
                minioService.uploadChunk(replicaNodeId, hash, encryptedChunk);
            }

            // Save metadata regardless (even if deduped)
            ChunkRecord chunkRecord = new ChunkRecord();
            chunkRecord.setFileRecord(fileRecord);
            chunkRecord.setChunkIndex(chunkIndex);
            chunkRecord.setHash(hash);
            chunkRecord.setNodeId(nodeId);
            chunkRecord.setReplicaNodeId(replicaNodeId);
            chunkRecord.setIv("embedded");  // IV is prepended in the bytes
            chunkRecord.setSize(chunk.length);
            chunkRepository.save(chunkRecord);

            chunkIndex++;
        }
    }

    // Fetch all chunks and reassemble into original file bytes
    public byte[] reassembleFile(FileRecord fileRecord) throws Exception {
        List<ChunkRecord> chunks = chunkRepository
                .findByFileRecordOrderByChunkIndexAsc(fileRecord);

        // Calculate total size
        int totalSize = chunks.stream()
                .mapToInt(ChunkRecord::getSize)
                .sum();

        byte[] result = new byte[totalSize];
        int offset = 0;

        for (ChunkRecord chunk : chunks) {
            byte[] encryptedChunk;

            // Try primary node first, fall back to replica
            try {
                encryptedChunk = minioService.downloadChunk(
                        chunk.getNodeId(), chunk.getHash());
            } catch (Exception e) {
                // Primary failed — try replica
                encryptedChunk = minioService.downloadChunk(
                        chunk.getReplicaNodeId(), chunk.getHash());
            }

            // Decrypt
            byte[] decryptedChunk = encryptionService.decrypt(encryptedChunk);

            // Copy into result array
            System.arraycopy(decryptedChunk, 0,
                    result, offset, decryptedChunk.length);
            offset += decryptedChunk.length;
        }

        return result;
    }

    // Delete all chunks of a file from MinIO and database
    public void deleteChunks(FileRecord fileRecord) {
        List<ChunkRecord> chunks = chunkRepository
                .findByFileRecordOrderByChunkIndexAsc(fileRecord);

        for (ChunkRecord chunk : chunks) {
            try {
                minioService.deleteChunk(chunk.getNodeId(), chunk.getHash());
            } catch (Exception ignored) {}
            try {
                minioService.deleteChunk(
                        chunk.getReplicaNodeId(), chunk.getHash());
            } catch (Exception ignored) {}
        }

        chunkRepository.deleteAll(chunks);
    }

    // SHA-256 hash helper
    private String sha256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        return HexFormat.of().formatHex(hash);
    }
}