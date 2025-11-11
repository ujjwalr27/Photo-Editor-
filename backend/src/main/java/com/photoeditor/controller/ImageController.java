package com.photoeditor.controller;

import com.photoeditor.dto.ImageMetadataResponse;
import com.photoeditor.dto.ImageUploadResponse;
import com.photoeditor.dto.TransformRequest;
import com.photoeditor.entity.User;
import com.photoeditor.repository.UserRepository;
import com.photoeditor.service.ImageService;
import com.photoeditor.service.TransformService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Images", description = "Image management endpoints")
public class ImageController {
    
    private final ImageService imageService;
    private final TransformService transformService;
    private final UserRepository userRepository;
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a new image")
    public ResponseEntity<ImageUploadResponse> uploadImage(
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) throws IOException {
        User user = getUserFromAuth(authentication);
        ImageUploadResponse response = imageService.uploadImage(file, user);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get all images for the authenticated user")
    public ResponseEntity<Page<ImageMetadataResponse>> getUserImages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        User user = getUserFromAuth(authentication);
        Pageable pageable = PageRequest.of(page, size);
        Page<ImageMetadataResponse> images = imageService.getUserImages(user, pageable);
        return ResponseEntity.ok(images);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get image metadata by ID")
    public ResponseEntity<ImageMetadataResponse> getImage(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User user = getUserFromAuth(authentication);
        ImageMetadataResponse response = imageService.getImageMetadata(id, user);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an image")
    public ResponseEntity<Map<String, String>> deleteImage(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User user = getUserFromAuth(authentication);
        imageService.deleteImage(id, user);
        return ResponseEntity.ok(Map.of("message", "Image deleted successfully"));
    }
    
    @PostMapping("/{id}/transform")
    @Operation(summary = "Apply transform pipeline to an image")
    public ResponseEntity<Map<String, String>> transformImage(
            @PathVariable UUID id,
            @RequestBody TransformRequest request,
            Authentication authentication
    ) throws IOException {
        User user = getUserFromAuth(authentication);
        String transformedUrl = transformService.applyTransformPipeline(id, request, user);
        return ResponseEntity.ok(Map.of(
                "message", "Transform applied successfully",
                "transformedUrl", transformedUrl
        ));
    }
    
    private User getUserFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

