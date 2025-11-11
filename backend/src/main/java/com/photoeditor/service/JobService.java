package com.photoeditor.service;

import com.photoeditor.dto.JobResponse;
import com.photoeditor.entity.Image;
import com.photoeditor.entity.Job;
import com.photoeditor.entity.User;
import com.photoeditor.enums.JobStatus;
import com.photoeditor.enums.JobType;
import com.photoeditor.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {
    
    private final JobRepository jobRepository;
    private final ImageService imageService;
    private final StorageService storageService;
    
    @Transactional
    public JobResponse createJob(UUID imageId, JobType jobType, String parameters, User user) {
        log.info("Creating job of type: {} for image: {}", jobType, imageId);
        
        Image image = imageService.getImageEntity(imageId, user);
        
        Job job = Job.builder()
                .user(user)
                .type(jobType)
                .status(JobStatus.PENDING)
                .inputImage(image)
                .parameters(parameters)
                .progress(0)
                .build();
        
        job = jobRepository.save(job);
        
        return mapToJobResponse(job);
    }
    
    public JobResponse getJobStatus(UUID jobId, User user) {
        Job job = jobRepository.findByIdAndUser(jobId, user)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        return mapToJobResponse(job);
    }
    
    public Page<JobResponse> getUserJobs(User user, Pageable pageable) {
        return jobRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::mapToJobResponse);
    }
    
    @Transactional
    public void updateJobStatus(UUID jobId, JobStatus status, Integer progress, String logs) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        job.setStatus(status);
        if (progress != null) {
            job.setProgress(progress);
        }
        if (logs != null) {
            job.setLogs(logs);
        }
        if (status == JobStatus.COMPLETED || status == JobStatus.FAILED) {
            job.setCompletedAt(LocalDateTime.now());
        }
        
        jobRepository.save(job);
    }
    
    @Transactional
    public void completeJob(UUID jobId, String outputPath) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        job.setStatus(JobStatus.COMPLETED);
        job.setOutputPath(outputPath);
        job.setProgress(100);
        job.setCompletedAt(LocalDateTime.now());
        
        jobRepository.save(job);
    }
    
    @Transactional
    public void failJob(UUID jobId, String errorMessage) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        job.setStatus(JobStatus.FAILED);
        job.setErrorMessage(errorMessage);
        job.setCompletedAt(LocalDateTime.now());
        
        jobRepository.save(job);
    }
    
    private JobResponse mapToJobResponse(Job job) {
        String outputUrl = null;
        if (job.getOutputPath() != null) {
            outputUrl = storageService.getPresignedUrl(job.getOutputPath(), 60);
        }
        
        return JobResponse.builder()
                .id(job.getId())
                .type(job.getType())
                .status(job.getStatus())
                .outputUrl(outputUrl)
                .progress(job.getProgress())
                .errorMessage(job.getErrorMessage())
                .createdAt(job.getCreatedAt())
                .completedAt(job.getCompletedAt())
                .build();
    }
}

