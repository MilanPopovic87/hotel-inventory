package com.milanpopovic.hotelinventory.controller;

import com.milanpopovic.hotelinventory.dto.ChatRequestDTO;
import com.milanpopovic.hotelinventory.dto.ChatResponseDTO;
import com.milanpopovic.hotelinventory.security.CustomUserDetails;
import com.milanpopovic.hotelinventory.service.ChatService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponseDTO chat(
            @RequestBody ChatRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String response = chatService.ask(request.getMessage(), userDetails);
        return new ChatResponseDTO(response);
    }
}
