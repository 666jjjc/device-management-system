package com.dms.device.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {

    /** 服务地址，如 http://127.0.0.1:9000 */
    private String endpoint;
    /** accessKey */
    private String accessKey;
    /** secretKey */
    private String secretKey;
    /** 桶名称 */
    private String bucket = "device-management";
    /** 浏览器访问地址 */
    private String publicBaseUrl;
    /** 预签名有效期（秒） */
    private long presignedExpiry = 604800;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
