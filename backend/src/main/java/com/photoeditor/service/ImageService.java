package com.photoeditor.service;

import com.photoeditor.dto.ImageMetadataResponse;
import com.photoeditor.dto.ImageUploadResponse;
import com.photoeditor.entity.Image;
import com.photoeditor.entity.User;
import com.photoeditor.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageService {
    
    private final ImageRepository imageRepository;
    private final StorageService storageService;
    private final ImageProcessingService imageProcessingService;
    
    @Transactional
    public ImageUploadResponse uploadImage(MultipartFile file, User user) throws IOException {
        log.info("Uploading image: {} for user: {}", file.getOriginalFilename(), user.getEmail());
        
        // Read image data
        byte[] imageData = file.getBytes();
        
        // Get image dimensions
        BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(imageData));
        if (bufferedImage == null) {
            throw new IOException("Invalid image file");
        }
        
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();
        
        // Calculate checksum
        String checksum = calculateChecksum(imageData);
        
        // Upload original image
        String storagePath = storageService.uploadFile(file, user.getId().toString());
        
        // Generate and upload thumbnail
        byte[] thumbnailData = imageProcessingService.generateThumbnail(imageData);
        String thumbnailPath = storageService.uploadBytes(
                thumbnailData,
                "image/jpeg",
                user.getId().toString(),
                "_thumb.jpg"
        );
        
        // Save metadata to database
        Image image = Image.builder()
                .user(user)
                .storagePath(storagePath)
                .thumbnailPath(thumbnailPath)
                .width(width)
                .height(height)
                .mimeType(file.getContentType())
                .size(file.getSize())
                .checksum(checksum)
                .originalFilename(file.getOriginalFilename())
                .build();
        
        image = imageRepository.save(image);
        
        // Generate presigned URL for thumbnail
        String thumbnailUrl = storageService.getPresignedUrl(thumbnailPath, 60);
        
        return ImageUploadResponse.builder()
                .imageId(image.getId())
                .storagePath(storagePath)
                .thumbnailUrl(thumbnailUrl)
                .width(width)
                .height(height)
                .size(file.getSize())
                .mimeType(file.getContentType())
                .message("Image uploaded successfully")
                .build();
    }
    
    public ImageMetadataResponse getImageMetadata(UUID imageId, User user) {
        Image image = imageRepository.findByIdAndUser(imageId, user)
                .orElseThrow(() -> new RuntimeException("Image not found"));
        
        String thumbnailUrl = storageService.getPresignedUrl(image.getThumbnailPath(), 60);
        String downloadUrl = storageService.getPresignedUrl(image.getStoragePath(), 60);
        
        return ImageMetadataResponse.builder()
                .id(image.getId())
                .storagePath(image.getStoragePath())
                .thumbnailUrl(thumbnailUrl)
                .downloadUrl(downloadUrl)
                .width(image.getWidth())
                .height(image.getHeight())
                .mimeType(image.getMimeType())
                .size(image.getSize())
                .originalFilename(image.getOriginalFilename())
                .createdAt(image.getCreatedAt())
                .build();
    }
    
    public Page<ImageMetadataResponse> getUserImages(User user, Pageable pageable) {
        return imageRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(image -> ImageMetadataResponse.builder()
                        .id(image.getId())
                        .storagePath(image.getStoragePath())
                        .thumbnailUrl(storageService.getPresignedUrl(image.getThumbnailPath(), 60))
                        .downloadUrl(storageService.getPresignedUrl(image.getStoragePath(), 60))
                        .width(image.getWidth())
                        .height(image.getHeight())
                        .mimeType(image.getMimeType())
                        .size(image.getSize())
                        .originalFilename(image.getOriginalFilename())
                        .createdAt(image.getCreatedAt())
                        .build());
    }
    
    @Transactional
    public void deleteImage(UUID imageId, User user) {
        Image image = imageRepository.findByIdAndUser(imageId, user)
                .orElseThrow(() -> new RuntimeException("Image not found"));
        
        // Delete from storage
        storageService.deleteFile(image.getStoragePath());
        if (image.getThumbnailPath() != null) {
            storageService.deleteFile(image.getThumbnailPath());
        }
        
        // Delete from database
        imageRepository.delete(image);
        
        log.info("Deleted image: {} for user: {}", imageId, user.getEmail());
    }
    
    public Image getImageEntity(UUID imageId, User user) {
        return imageRepository.findByIdAndUser(imageId, user)
                .orElseThrow(() -> new RuntimeException("Image not found"));
    }
    
    private String calculateChecksum(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}

