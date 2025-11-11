package com.photoeditor.service;

import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
@Slf4j
public class ImageProcessingService {
    
    @Value("${app.thumbnail.width:200}")
    private int thumbnailWidth;
    
    @Value("${app.thumbnail.height:200}")
    private int thumbnailHeight;
    
    public byte[] generateThumbnail(byte[] imageData) throws IOException {
        try (InputStream inputStream = new ByteArrayInputStream(imageData);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            
            Thumbnails.of(inputStream)
                    .size(thumbnailWidth, thumbnailHeight)
                    .keepAspectRatio(true)
                    .outputFormat("jpg")
                    .outputQuality(0.85)
                    .toOutputStream(outputStream);
            
            return outputStream.toByteArray();
        }
    }
    
    public byte[] cropImage(byte[] imageData, int x, int y, int width, int height) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageData));
        
        // Ensure crop dimensions are within bounds
        x = Math.max(0, Math.min(x, originalImage.getWidth()));
        y = Math.max(0, Math.min(y, originalImage.getHeight()));
        width = Math.min(width, originalImage.getWidth() - x);
        height = Math.min(height, originalImage.getHeight() - y);
        
        BufferedImage croppedImage = originalImage.getSubimage(x, y, width, height);
        
        return bufferedImageToBytes(croppedImage, "png");
    }
    
    public byte[] resizeImage(byte[] imageData, Integer width, Integer height) throws IOException {
        try (InputStream inputStream = new ByteArrayInputStream(imageData);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            
            if (width != null && height != null) {
                Thumbnails.of(inputStream)
                        .size(width, height)
                        .keepAspectRatio(false)
                        .toOutputStream(outputStream);
            } else if (width != null) {
                Thumbnails.of(inputStream)
                        .width(width)
                        .toOutputStream(outputStream);
            } else if (height != null) {
                Thumbnails.of(inputStream)
                        .height(height)
                        .toOutputStream(outputStream);
            }
            
            return outputStream.toByteArray();
        }
    }
    
    public byte[] rotateImage(byte[] imageData, int angle) throws IOException {
        try (InputStream inputStream = new ByteArrayInputStream(imageData);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            
            Thumbnails.of(inputStream)
                    .scale(1.0)
                    .rotate(angle)
                    .toOutputStream(outputStream);
            
            return outputStream.toByteArray();
        }
    }
    
    public byte[] flipImage(byte[] imageData, boolean horizontal, boolean vertical) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageData));
        
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        
        BufferedImage flippedImage = new BufferedImage(width, height, originalImage.getType());
        Graphics2D g = flippedImage.createGraphics();
        
        if (horizontal && vertical) {
            g.drawImage(originalImage, width, height, 0, 0, 0, 0, width, height, null);
        } else if (horizontal) {
            g.drawImage(originalImage, width, 0, 0, height, 0, 0, width, height, null);
        } else if (vertical) {
            g.drawImage(originalImage, 0, height, width, 0, 0, 0, width, height, null);
        }
        
        g.dispose();
        
        return bufferedImageToBytes(flippedImage, "png");
    }
    
    public byte[] adjustBrightness(byte[] imageData, double factor) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageData));
        BufferedImage adjustedImage = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );
        
        for (int y = 0; y < originalImage.getHeight(); y++) {
            for (int x = 0; x < originalImage.getWidth(); x++) {
                Color color = new Color(originalImage.getRGB(x, y));
                
                int r = (int) Math.min(255, color.getRed() * factor);
                int g = (int) Math.min(255, color.getGreen() * factor);
                int b = (int) Math.min(255, color.getBlue() * factor);
                
                Color newColor = new Color(r, g, b);
                adjustedImage.setRGB(x, y, newColor.getRGB());
            }
        }
        
        return bufferedImageToBytes(adjustedImage, "png");
    }
    
    public byte[] applySepia(byte[] imageData) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageData));
        BufferedImage sepiaImage = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );
        
        for (int y = 0; y < originalImage.getHeight(); y++) {
            for (int x = 0; x < originalImage.getWidth(); x++) {
                Color color = new Color(originalImage.getRGB(x, y));
                
                int r = color.getRed();
                int g = color.getGreen();
                int b = color.getBlue();
                
                int tr = (int) (0.393 * r + 0.769 * g + 0.189 * b);
                int tg = (int) (0.349 * r + 0.686 * g + 0.168 * b);
                int tb = (int) (0.272 * r + 0.534 * g + 0.131 * b);
                
                tr = Math.min(255, tr);
                tg = Math.min(255, tg);
                tb = Math.min(255, tb);
                
                Color newColor = new Color(tr, tg, tb);
                sepiaImage.setRGB(x, y, newColor.getRGB());
            }
        }
        
        return bufferedImageToBytes(sepiaImage, "png");
    }
    
    public byte[] applyGrayscale(byte[] imageData) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageData));
        BufferedImage grayscaleImage = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY
        );
        
        Graphics2D g = grayscaleImage.createGraphics();
        g.drawImage(originalImage, 0, 0, null);
        g.dispose();
        
        return bufferedImageToBytes(grayscaleImage, "png");
    }
    
    private byte[] bufferedImageToBytes(BufferedImage image, String format) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, format, outputStream);
            return outputStream.toByteArray();
        }
    }
    
    public BufferedImage bytesToBufferedImage(byte[] imageData) throws IOException {
        return ImageIO.read(new ByteArrayInputStream(imageData));
    }
}

