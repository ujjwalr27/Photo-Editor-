package com.photoeditor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageMetadataResponse {
    private UUID id;
    private String storagePath;
    private String thumbnailUrl;
    private String downloadUrl;
    private Integer width;
    private Integer height;
    private String mimeType;
    private Long size;
    private String originalFilename;
    private LocalDateTime createdAt;
}

