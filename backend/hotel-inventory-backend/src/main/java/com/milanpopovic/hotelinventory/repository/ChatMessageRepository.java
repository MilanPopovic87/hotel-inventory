package com.milanpopovic.hotelinventory.repository;

import com.milanpopovic.hotelinventory.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findTop10ByUsernameOrderByTimestampDesc(String username);
}
