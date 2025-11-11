package com.photoeditor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageUploadResponse {
    private UUID imageId;
    private String storagePath;
    private String thumbnailUrl;
    private Integer width;
    private Integer height;
    private Long size;
    private String mimeType;
    private String message;
}

