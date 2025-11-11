package com.photoeditor.controller;

import com.photoeditor.dto.JobResponse;
import com.photoeditor.entity.User;
import com.photoeditor.enums.JobType;
import com.photoeditor.repository.UserRepository;
import com.photoeditor.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Jobs", description = "Background job management endpoints")
public class JobController {
    
    private final JobService jobService;
    private final UserRepository userRepository;
    
    @PostMapping
    @Operation(summary = "Create a new background job")
    public ResponseEntity<JobResponse> createJob(
            @RequestBody Map<String, Object> request,
            Authentication authentication
    ) {
        User user = getUserFromAuth(authentication);
        
        UUID imageId = UUID.fromString((String) request.get("imageId"));
        JobType jobType = JobType.valueOf((String) request.get("type"));
        String parameters = request.get("parameters") != null ? 
                request.get("parameters").toString() : null;
        
        JobResponse response = jobService.createJob(imageId, jobType, parameters, user);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get job status by ID")
    public ResponseEntity<JobResponse> getJobStatus(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User user = getUserFromAuth(authentication);
        JobResponse response = jobService.getJobStatus(id, user);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get all jobs for the authenticated user")
    public ResponseEntity<Page<JobResponse>> getUserJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        User user = getUserFromAuth(authentication);
        Pageable pageable = PageRequest.of(page, size);
        Page<JobResponse> jobs = jobService.getUserJobs(user, pageable);
        return ResponseEntity.ok(jobs);
    }
    
    private User getUserFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

