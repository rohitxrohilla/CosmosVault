package com.dfs.backend.service;

import io.minio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

@Service
public class MinioService {

    private final MinioClient node0;
    private final MinioClient node1;
    private final MinioClient node2;

    @Value("${minio.bucket}")
    private String bucket;

    public MinioService(
            @Qualifier("minioNode0") MinioClient node0,
            @Qualifier("minioNode1") MinioClient node1,
            @Qualifier("minioNode2") MinioClient node2) {
        this.node0 = node0;
        this.node1 = node1;
        this.node2 = node2;
    }

    // Get the right MinioClient by node index
    public MinioClient getNode(int nodeIndex) {
        return switch (nodeIndex) {
            case 0 -> node0;
            case 1 -> node1;
            case 2 -> node2;
            default -> throw new IllegalArgumentException(
                    "Invalid node index: " + nodeIndex);
        };
    }

    // Make sure bucket exists on a node
    public void ensureBucketExists(int nodeIndex) throws Exception {
        MinioClient client = getNode(nodeIndex);
        boolean exists = client.bucketExists(
                BucketExistsArgs.builder().bucket(bucket).build()
        );
        if (!exists) {
            client.makeBucket(
                    MakeBucketArgs.builder().bucket(bucket).build()
            );
        }
    }

    // Upload chunk bytes to a specific node
    public void uploadChunk(int nodeIndex,
                            String objectName,
                            byte[] data) throws Exception {
        ensureBucketExists(nodeIndex);
        MinioClient client = getNode(nodeIndex);
        client.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .stream(new ByteArrayInputStream(data),
                                data.length, -1)
                        .contentType("application/octet-stream")
                        .build()
        );
    }

    // Download chunk bytes from a specific node
    public byte[] downloadChunk(int nodeIndex,
                                String objectName) throws Exception {
        MinioClient client = getNode(nodeIndex);
        try (InputStream stream = client.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .build())) {
            return stream.readAllBytes();
        }
    }

    // Delete chunk from a specific node
    public void deleteChunk(int nodeIndex,
                            String objectName) throws Exception {
        MinioClient client = getNode(nodeIndex);
        client.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .build()
        );
    }

    // Ping a node to check if it's alive
    public boolean isNodeHealthy(int nodeIndex) {
        try {
            MinioClient client = getNode(nodeIndex);
            client.listBuckets();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}