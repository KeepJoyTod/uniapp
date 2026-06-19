package com.amberstudio.file;

import io.minio.*;
import io.minio.errors.MinioException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageService {

    private final FileStorageConfig config;
    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        minioClient = MinioClient.builder()
                .endpoint(config.getEndpoint())
                .credentials(config.getAccessKey(), config.getSecretKey())
                .build();
        ensureBucketExists();
    }

    private void ensureBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(config.getBucket()).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(config.getBucket()).build());
                // 设置公开读取策略
                String policy = """
                    {
                        "Version": "2012-10-17",
                        "Statement": [{
                            "Effect": "Allow",
                            "Principal": {"AWS": ["*"]},
                            "Action": ["s3:GetObject"],
                            "Resource": ["arn:aws:s3:::%s/*"]
                        }]
                    }
                    """.formatted(config.getBucket());
                minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                        .bucket(config.getBucket()).config(policy).build());
                log.info("Bucket {} created with public read policy", config.getBucket());
            }
        } catch (Exception e) {
            log.error("Failed to initialize bucket", e);
        }
    }

    /**
     * 上传文件并返回公开访问 URL
     */
    public FileUploadResult upload(MultipartFile file, String directory) {
        try {
            String key = generateKey(directory, file.getOriginalFilename());

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(config.getBucket())
                    .object(key)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            String url = config.getPublicBaseUrl() + "/" + key;
            log.info("File uploaded: {} -> {}", file.getOriginalFilename(), key);

            return new FileUploadResult(key, url, file.getOriginalFilename(),
                    file.getSize(), file.getContentType());
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 上传字节流
     */
    public FileUploadResult uploadBytes(byte[] data, String directory, String filename, String contentType) {
        try {
            String key = generateKey(directory, filename);

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(config.getBucket())
                    .object(key)
                    .stream(new java.io.ByteArrayInputStream(data), data.length, -1)
                    .contentType(contentType)
                    .build());

            String url = config.getPublicBaseUrl() + "/" + key;
            return new FileUploadResult(key, url, filename, (long) data.length, contentType);
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 获取文件流（用于下载）
     */
    public InputStream download(String key) {
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(config.getBucket())
                    .object(key)
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("文件下载失败", e);
        }
    }

    /**
     * 删除文件
     */
    public void delete(String key) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(config.getBucket())
                    .object(key)
                    .build());
            log.info("File deleted: {}", key);
        } catch (Exception e) {
            throw new RuntimeException("文件删除失败", e);
        }
    }

    /**
     * 获取公开访问 URL
     */
    public String getPublicUrl(String key) {
        return config.getPublicBaseUrl() + "/" + key;
    }

    /**
     * 获取短期授权访问 URL。生产环境不应直接暴露长期公开对象地址。
     */
    public String getPresignedUrl(String key, int expiresInSeconds) {
        try {
            int expires = Math.max(60, Math.min(expiresInSeconds, 7 * 24 * 60 * 60));
            return minioClient.getPresignedObjectUrl(
                    io.minio.GetPresignedObjectUrlArgs.builder()
                            .method(io.minio.http.Method.GET)
                            .bucket(config.getBucket())
                            .object(key)
                            .expiry(expires, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("文件授权地址生成失败", e);
        }
    }

    private String generateKey(String directory, String originalFilename) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return directory + "/" + date + "/" + UUID.randomUUID() + ext;
    }

    public record FileUploadResult(String key, String url, String originalName,
                                   Long fileSize, String contentType) {}
}
