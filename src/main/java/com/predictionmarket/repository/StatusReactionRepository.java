package com.predictionmarket.repository;

import com.predictionmarket.model.entity.StatusPost;
import com.predictionmarket.model.entity.StatusReaction;
import com.predictionmarket.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StatusReactionRepository extends JpaRepository<StatusReaction, Long> {

    long countByStatusAndReaction(StatusPost status, StatusReaction.ReactionType reaction);

    Optional<StatusReaction> findByStatusAndUser(StatusPost status, User user);

    List<StatusReaction> findByStatusInAndUser(List<StatusPost> statuses, User user);

    long countByUserEmailEndingWith(String emailSuffix);
}

