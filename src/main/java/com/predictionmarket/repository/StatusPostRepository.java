package com.predictionmarket.repository;

import com.predictionmarket.model.entity.StatusPost;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusPostRepository extends JpaRepository<StatusPost, Long> {
    long countByUserEmailEndingWith(String emailSuffix);
}

