package com.example.spring_ai_example.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory) {
        this.chatClient = chatClientBuilder.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
        .build();
    }

    @GetMapping("/chat")
    public ChatResponse chat() {
        return chatClient.prompt().user("Hello?").call().chatResponse();
    }

    @GetMapping("/stream")
    public Flux<String> stream() {
        return chatClient.prompt()
                .user("Tell me a story in a streaming fashion.")
                .stream()
                .content();
    }

    @PostMapping("/myname")
    public String myName(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
