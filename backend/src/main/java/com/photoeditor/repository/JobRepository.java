package com.photoeditor.repository;

import com.photoeditor.entity.Job;
import com.photoeditor.entity.User;
import com.photoeditor.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {
    Page<Job> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    Optional<Job> findByIdAndUser(UUID id, User user);
    List<Job> findByStatus(JobStatus status);
}

