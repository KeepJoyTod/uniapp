package com.amberstudio.file;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "file.storage")
public class FileStorageConfig {

    private String type = "minio";
    private String endpoint;
    private String bucket;
    private String accessKey;
    private String secretKey;
    private String publicBaseUrl;
}