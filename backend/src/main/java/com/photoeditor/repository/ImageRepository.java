package com.photoeditor.repository;

import com.photoeditor.entity.Image;
import com.photoeditor.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ImageRepository extends JpaRepository<Image, UUID> {
    Page<Image> findByUser(User user, Pageable pageable);
    Page<Image> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    Optional<Image> findByIdAndUser(UUID id, User user);
}

