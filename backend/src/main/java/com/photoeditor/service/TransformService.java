package com.photoeditor.service;

import com.photoeditor.dto.TransformRequest;
import com.photoeditor.entity.Image;
import com.photoeditor.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransformService {
    
    private final ImageService imageService;
    private final StorageService storageService;
    private final ImageProcessingService imageProcessingService;
    
    public String applyTransformPipeline(UUID imageId, TransformRequest request, User user) throws IOException {
        log.info("Applying transform pipeline to image: {} for user: {}", imageId, user.getEmail());
        
        // Get the image
        Image image = imageService.getImageEntity(imageId, user);
        
        // Download the image from storage
        byte[] imageData;
        try (InputStream inputStream = storageService.downloadFile(image.getStoragePath())) {
            imageData = inputStream.readAllBytes();
        }
        
        // Apply each operation in the pipeline
        for (TransformRequest.TransformOperation operation : request.getPipeline()) {
            log.debug("Applying operation: {}", operation.getOp());
            imageData = applyOperation(imageData, operation);
        }
        
        // Determine output format
        String outputFormat = request.getOutputFormat() != null ? request.getOutputFormat() : "png";
        String contentType = "image/" + outputFormat;
        
        // Upload the transformed image
        String transformedPath = storageService.uploadBytes(
                imageData,
                contentType,
                user.getId().toString(),
                "_transformed." + outputFormat
        );
        
        // Generate presigned URL
        return storageService.getPresignedUrl(transformedPath, 60);
    }
    
    private byte[] applyOperation(byte[] imageData, TransformRequest.TransformOperation operation) throws IOException {
        return switch (operation.getOp()) {
            case "crop" -> imageProcessingService.cropImage(
                    imageData,
                    operation.getX(),
                    operation.getY(),
                    operation.getW(),
                    operation.getH()
            );
            case "resize" -> imageProcessingService.resizeImage(
                    imageData,
                    operation.getWidth(),
                    operation.getHeight()
            );
            case "rotate" -> imageProcessingService.rotateImage(
                    imageData,
                    operation.getAngle() != null ? operation.getAngle() : 0
            );
            case "flip" -> imageProcessingService.flipImage(
                    imageData,
                    operation.getHorizontal() != null && operation.getHorizontal(),
                    operation.getVertical() != null && operation.getVertical()
            );
            case "adjust" -> {
                if (operation.getBrightness() != null) {
                    yield imageProcessingService.adjustBrightness(imageData, operation.getBrightness());
                }
                yield imageData;
            }
            case "filter" -> {
                if ("sepia".equals(operation.getName())) {
                    yield imageProcessingService.applySepia(imageData);
                } else if ("grayscale".equals(operation.getName())) {
                    yield imageProcessingService.applyGrayscale(imageData);
                }
                yield imageData;
            }
            default -> {
                log.warn("Unknown operation: {}", operation.getOp());
                yield imageData;
            }
        };
    }
}

