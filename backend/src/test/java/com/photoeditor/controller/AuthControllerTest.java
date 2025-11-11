package com.photoeditor.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.photoeditor.dto.AuthRequest;
import com.photoeditor.dto.AuthResponse;
import com.photoeditor.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private AuthService authService;
    
    @Test
    void testRegister_Success() throws Exception {
        // Prepare
        AuthRequest request = new AuthRequest("test@example.com", "password123");
        AuthResponse response = AuthResponse.builder()
                .token("jwt-token")
                .type("Bearer")
                .userId(UUID.randomUUID())
                .email("test@example.com")
                .roles(Set.of("USER"))
                .build();
        
        when(authService.register(any(AuthRequest.class))).thenReturn(response);
        
        // Execute & Verify
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }
    
    @Test
    void testLogin_Success() throws Exception {
        // Prepare
        AuthRequest request = new AuthRequest("test@example.com", "password123");
        AuthResponse response = AuthResponse.builder()
                .token("jwt-token")
                .type("Bearer")
                .userId(UUID.randomUUID())
                .email("test@example.com")
                .roles(Set.of("USER"))
                .build();
        
        when(authService.login(any(AuthRequest.class))).thenReturn(response);
        
        // Execute & Verify
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }
}

