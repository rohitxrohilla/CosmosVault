package com.dfs.backend.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig {

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    @Value("${minio.node0.url}")
    private String node0Url;

    @Value("${minio.node1.url}")
    private String node1Url;

    @Value("${minio.node2.url}")
    private String node2Url;

    @Bean(name = "minioNode0")
    public MinioClient minioNode0() {
        return MinioClient.builder()
                .endpoint(node0Url)
                .credentials(accessKey, secretKey)
                .build();
    }

    @Bean(name = "minioNode1")
    public MinioClient minioNode1() {
        return MinioClient.builder()
                .endpoint(node1Url)
                .credentials(accessKey, secretKey)
                .build();
    }

    @Bean(name = "minioNode2")
    public MinioClient minioNode2() {
        return MinioClient.builder()
                .endpoint(node2Url)
                .credentials(accessKey, secretKey)
                .build();
    }
}