package com.milanpopovic.hotelinventory.service;

import com.milanpopovic.hotelinventory.entity.Booking;
import com.milanpopovic.hotelinventory.entity.ChatMessage;
import com.milanpopovic.hotelinventory.repository.ChatMessageRepository;
import com.milanpopovic.hotelinventory.security.CustomUserDetails;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Profile("ai")   // active ONLY when AI is enabled
@Service
public class ChatServiceAI extends ChatService{

    private final ChatClient chatClient;
    private final RoomService roomService;
    private final BookingService bookingService;
    private final ChatMessageRepository chatMessageRepository;


    public ChatServiceAI(ChatClient.Builder builder,
                         RoomService roomService,
                         BookingService bookingService,
                         ChatMessageRepository chatMessageRepository) {
        this.chatClient = builder.build();
        this.roomService = roomService;
        this.bookingService = bookingService;
        this.chatMessageRepository = chatMessageRepository;
    }

    private String resolveContext(String message, CustomUserDetails user) {

        String lower = message.toLowerCase();

        //  Rooms context
        if (lower.contains("room")) {
            long available = roomService.countAvailableRooms();
            return "Available rooms: " + available;
        }

        //  Bookings context (user-specific)
        if (lower.contains("booking") || lower.contains("bookings")) {
            List<Booking> bookings =
                    bookingService.getBookingsByUserId(user.getId());

            if (bookings.isEmpty()) {
                return "No bookings found for user " + user.getUsername();
            }

            return bookings.stream()
                    .map(b -> "Booking ID: " + b.getId()
                            + ", Room: " + b.getRoom().getName()
                            + ", Check-in: " + b.getCheckInDate()
                            + ", Check-out: " + b.getCheckOutDate())
                    .collect(Collectors.joining("\n"));
        }

        return "NO_DATA";
    }

    @Override
    public String ask(String message, CustomUserDetails userDetails) {

        String username = userDetails.getUsername();
        String role = userDetails.getAuthorities().toString();

        //  save USER message (FIRST)
        chatMessageRepository.save(
                new ChatMessage(username, message, "USER")
        );

        //  load memory (after saving user message)
        List<ChatMessage> history =
                chatMessageRepository
                        .findTop10ByUsernameOrderByTimestampDesc(username)
                        .stream()
                        .sorted(Comparator.comparing(ChatMessage::getTimestamp)) // oldest → newest
                        .toList();

        String memory = history.stream()
                .map(m -> m.getRole() + ": " + m.getMessage())
                .collect(Collectors.joining("\n"));

        //  resolve DB context (bookings, rooms, etc.)
        String context = resolveContext(message, userDetails);

        // build system prompt
        String systemPrompt = """
        You are an assistant for a hotel management system.

        Behavior rules:
        - Be concise and direct
        - Do NOT provide long explanations or introductions
        - Do NOT repeat user role or system context
        - Do NOT ask unnecessary follow-up questions

        Data rules:
        - Use ONLY "System data" for factual answers (bookings, rooms, etc.)
        - DO NOT invent or assume missing data
        - If System data = NO_DATA → reply exactly: "No data available"

        Response rules:
        - If data exists → format it cleanly (bullet points or short sentences)
        - Do NOT include the phrase "System data" in the answer
        - For general questions → respond briefly (1–2 sentences max)

        Current user:
        Username: %s
        Role: %s

        Conversation history:
        %s

        System data:
        %s
        """.formatted(username, role, memory, context);

        //  call AI
        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .call()
                .content();

        //  save AI response (AFTER AI call)
        chatMessageRepository.save(
                new ChatMessage(username, response, "AI")
        );

        return response;
    }
}
