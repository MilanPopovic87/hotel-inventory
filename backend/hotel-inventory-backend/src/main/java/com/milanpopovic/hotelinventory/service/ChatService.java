package com.milanpopovic.hotelinventory.service;

import com.milanpopovic.hotelinventory.security.CustomUserDetails;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Profile("!ai")   // active when AI is NOT enabled
@Service
public class ChatService {

    public String ask(String message, CustomUserDetails user) {
        return "AI is disabled. Run with 'ai' profile.";
    }
}
