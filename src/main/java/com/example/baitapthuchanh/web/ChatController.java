package com.example.baitapthuchanh.web;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@ConditionalOnBean(ChatClient.class)
public class ChatController {
    private final ChatClient chatClient;
    public ChatController(ChatClient chatClient) { this.chatClient = chatClient; }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String conversationId = request.conversationId() == null || request.conversationId().isBlank()
                ? UUID.randomUUID().toString() : request.conversationId();
        if (request.message() == null || request.message().isBlank()) throw new ChatInputException("message không được để trống.");
        String answer = chatClient.prompt().user(request.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call().content();
        return new ChatResponse(conversationId, answer);
    }

    public record ChatRequest(String conversationId, String message) {}
    public record ChatResponse(String conversationId, String answer) {}
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    static class ChatInputException extends RuntimeException { ChatInputException(String message) { super(message); } }
}
