package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.model.dto.request.StatusCommentRequest;
import com.predictionmarket.model.dto.request.StatusCreateRequest;
import com.predictionmarket.model.dto.response.StatusCommentResponse;
import com.predictionmarket.model.dto.response.StatusResponse;
import com.predictionmarket.model.entity.StatusComment;
import com.predictionmarket.model.entity.StatusPost;
import com.predictionmarket.model.entity.StatusReaction;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.StatusCommentRepository;
import com.predictionmarket.repository.StatusPostRepository;
import com.predictionmarket.repository.StatusReactionRepository;
import com.predictionmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StatusService {

    private final StatusPostRepository statusPostRepository;
    private final StatusReactionRepository statusReactionRepository;
    private final StatusCommentRepository statusCommentRepository;
    private final UserRepository userRepository;

    @Transactional
    public StatusResponse createStatus(Long userId, StatusCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        StatusPost status = StatusPost.builder()
                .user(user)
                .content(request.getContent().trim())
                .build();
        StatusPost saved = statusPostRepository.save(status);

        return toResponse(saved, 0, 0, 0, null);
    }

    @Transactional(readOnly = true)
    public Page<StatusResponse> getFeed(Long userId, int page, int size) {
        if (size > 50) {
            size = 50;
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<StatusPost> posts = statusPostRepository.findAll(pageable);

        User currentUser = null;
        if (userId != null) {
            currentUser = userRepository.findById(userId).orElse(null);
        }

        User finalCurrentUser = currentUser;
        return posts.map(p -> buildStatusResponseWithAggregates(p, finalCurrentUser));
    }

    @Transactional
    public StatusResponse react(Long userId, Long statusId, StatusReaction.ReactionType reactionType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        StatusPost status = statusPostRepository.findById(statusId)
                .orElseThrow(() -> new AppException(ErrorCode.STATUS_NOT_FOUND));

        Optional<StatusReaction> existingOpt = statusReactionRepository.findByStatusAndUser(status, user);
        StatusReaction myReaction;
        if (existingOpt.isPresent()) {
            myReaction = existingOpt.get();
            myReaction.setReaction(reactionType);
        } else {
            myReaction = StatusReaction.builder()
                    .status(status)
                    .user(user)
                    .reaction(reactionType)
                    .build();
        }
        statusReactionRepository.save(myReaction);

        return buildStatusResponseWithAggregates(status, user);
    }

    @Transactional
    public StatusResponse clearReaction(Long userId, Long statusId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        StatusPost status = statusPostRepository.findById(statusId)
                .orElseThrow(() -> new AppException(ErrorCode.STATUS_NOT_FOUND));

        statusReactionRepository.findByStatusAndUser(status, user)
                .ifPresent(statusReactionRepository::delete);

        return buildStatusResponseWithAggregates(status, user);
    }

    @Transactional
    public StatusCommentResponse addComment(Long userId, Long statusId, StatusCommentRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        StatusPost status = statusPostRepository.findById(statusId)
                .orElseThrow(() -> new AppException(ErrorCode.STATUS_NOT_FOUND));

        StatusComment comment = StatusComment.builder()
                .status(status)
                .user(user)
                .content(request.getContent().trim())
                .build();
        StatusComment saved = statusCommentRepository.save(comment);

        return toCommentResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StatusCommentResponse> getComments(Long statusId) {
        StatusPost status = statusPostRepository.findById(statusId)
                .orElseThrow(() -> new AppException(ErrorCode.STATUS_NOT_FOUND));
        return statusCommentRepository.findByStatusOrderByCreatedAtAsc(status).stream()
                .map(this::toCommentResponse)
                .toList();
    }

    private StatusResponse buildStatusResponseWithAggregates(StatusPost status, User currentUser) {
        long likes = statusReactionRepository.countByStatusAndReaction(status, StatusReaction.ReactionType.LIKE);
        long dislikes = statusReactionRepository.countByStatusAndReaction(status, StatusReaction.ReactionType.DISLIKE);
        long comments = statusCommentRepository.countByStatus(status);

        StatusReaction.ReactionType myReaction = null;
        if (currentUser != null) {
            myReaction = statusReactionRepository.findByStatusAndUser(status, currentUser)
                    .map(StatusReaction::getReaction)
                    .orElse(null);
        }

        return toResponse(status, likes, dislikes, comments, myReaction);
    }

    private StatusResponse toResponse(StatusPost status,
                                      long likeCount,
                                      long dislikeCount,
                                      long commentCount,
                                      StatusReaction.ReactionType myReaction) {
        return StatusResponse.builder()
                .id(status.getId())
                .userId(status.getUser().getId())
                .username(status.getUser().getUsername())
                .content(status.getContent())
                .createdAt(status.getCreatedAt())
                .likeCount(likeCount)
                .dislikeCount(dislikeCount)
                .commentCount(commentCount)
                .myReaction(myReaction)
                .build();
    }

    private StatusCommentResponse toCommentResponse(StatusComment comment) {
        return StatusCommentResponse.builder()
                .id(comment.getId())
                .userId(comment.getUser().getId())
                .username(comment.getUser().getUsername())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}

