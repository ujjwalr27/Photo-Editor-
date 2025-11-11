package com.photoeditor.service;

import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class StorageService {
    
    private final MinioClient minioClient;
    
    @Value("${minio.bucket}")
    private String bucketName;
    
    public void ensureBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build());
            
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build());
                log.info("Created bucket: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("Error ensuring bucket exists", e);
            throw new RuntimeException("Failed to ensure bucket exists", e);
        }
    }
    
    public String uploadFile(MultipartFile file, String userId) throws IOException {
        ensureBucketExists();
        
        String fileName = generateFileName(file.getOriginalFilename(), userId);
        
        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            
            log.info("Uploaded file: {} to bucket: {}", fileName, bucketName);
            return fileName;
        } catch (Exception e) {
            log.error("Error uploading file", e);
            throw new IOException("Failed to upload file", e);
        }
    }
    
    public String uploadBytes(byte[] data, String contentType, String userId, String extension) throws IOException {
        ensureBucketExists();
        
        String fileName = generateFileName("file" + extension, userId);
        
        try (InputStream inputStream = new ByteArrayInputStream(data)) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(inputStream, data.length, -1)
                            .contentType(contentType)
                            .build()
            );
            
            log.info("Uploaded bytes: {} to bucket: {}", fileName, bucketName);
            return fileName;
        } catch (Exception e) {
            log.error("Error uploading bytes", e);
            throw new IOException("Failed to upload bytes", e);
        }
    }
    
    public InputStream downloadFile(String fileName) throws IOException {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );
        } catch (Exception e) {
            log.error("Error downloading file: {}", fileName, e);
            throw new IOException("Failed to download file", e);
        }
    }
    
    public String getPresignedUrl(String fileName, int expiryMinutes) {
        try {
            String presignedUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(fileName)
                            .expiry(expiryMinutes, TimeUnit.MINUTES)
                            .build()
            );
            
            // Replace Docker container hostname with localhost for browser access
            // This handles both "minio:9000" (Docker network) and other container names
            presignedUrl = presignedUrl.replace("minio:9000", "localhost:9000");
            presignedUrl = presignedUrl.replace("http://minio:", "http://localhost:");
            
            log.debug("Generated presigned URL: {}", presignedUrl);
            return presignedUrl;
        } catch (Exception e) {
            log.error("Error generating presigned URL for: {}", fileName, e);
            throw new RuntimeException("Failed to generate presigned URL", e);
        }
    }
    
    public void deleteFile(String fileName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );
            log.info("Deleted file: {}", fileName);
        } catch (Exception e) {
            log.error("Error deleting file: {}", fileName, e);
            throw new RuntimeException("Failed to delete file", e);
        }
    }
    
    private String generateFileName(String originalFilename, String userId) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return String.format("%s/%s%s", userId, UUID.randomUUID(), extension);
    }
}

