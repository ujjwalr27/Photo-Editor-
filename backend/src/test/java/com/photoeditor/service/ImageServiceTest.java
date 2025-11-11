package com.photoeditor.service;

import com.photoeditor.entity.Image;
import com.photoeditor.entity.User;
import com.photoeditor.repository.ImageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImageServiceTest {
    
    @Mock
    private ImageRepository imageRepository;
    
    @Mock
    private StorageService storageService;
    
    @Mock
    private ImageProcessingService imageProcessingService;
    
    @InjectMocks
    private ImageService imageService;
    
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .passwordHash("hashedpassword")
                .roles(Set.of("USER"))
                .enabled(true)
                .build();
    }
    
    @Test
    void testUploadImage_Success() throws Exception {
        // Prepare test data
        byte[] imageBytes = new byte[]{1, 2, 3, 4};
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                imageBytes
        );
        
        // Mock behaviors
        when(storageService.uploadFile(any(), any())).thenReturn("path/to/image.jpg");
        when(storageService.uploadBytes(any(), any(), any(), any())).thenReturn("path/to/thumb.jpg");
        when(imageProcessingService.generateThumbnail(any())).thenReturn(imageBytes);
        when(storageService.getPresignedUrl(any(), anyInt())).thenReturn("https://presigned-url");
        when(imageRepository.save(any(Image.class))).thenAnswer(invocation -> {
            Image image = invocation.getArgument(0);
            image.setId(UUID.randomUUID());
            return image;
        });
        
        // Execute
        var response = imageService.uploadImage(file, testUser);
        
        // Verify
        assertNotNull(response);
        assertNotNull(response.getImageId());
        assertEquals("path/to/image.jpg", response.getStoragePath());
        verify(imageRepository, times(1)).save(any(Image.class));
    }
}

