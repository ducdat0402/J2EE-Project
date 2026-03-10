package com.predictionmarket.repository;

import com.predictionmarket.model.entity.ChatMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("select m from ChatMessage m order by m.id desc")
    List<ChatMessage> findRecent(Pageable pageable);

    List<ChatMessage> findByIdGreaterThanOrderByIdAsc(Long id);
}

