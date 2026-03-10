package com.predictionmarket.repository;

import com.predictionmarket.model.entity.StatusComment;
import com.predictionmarket.model.entity.StatusPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatusCommentRepository extends JpaRepository<StatusComment, Long> {

    long countByStatus(StatusPost status);

    List<StatusComment> findByStatusOrderByCreatedAtAsc(StatusPost status);

    long countByUserEmailEndingWith(String emailSuffix);
}

