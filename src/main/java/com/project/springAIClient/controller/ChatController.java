package com.project.springAIClient.controller;

import com.project.springAIClient.dto.ChatRequest;
import com.project.springAIClient.dto.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    private final ChatClient chatClient;

    @Value("classpath:systemMessageTemplate.st")
    private Resource resource;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        try {
            logger.debug("Processing chat request from user: {}", request.getUsername());
            
            String response = chatClient.prompt(request.getMessage())
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, request.getUsername()))
                    .call()
                    .content();
            
            logger.debug("Chat request processed successfully for user: {}", request.getUsername());
            return ResponseEntity.ok(new ChatResponse(response));
        } catch (Exception e) {
            logger.error("Error processing chat request for user: {}", request.getUsername(), e);
            throw new RuntimeException("Failed to process chat request", e);
        }
    }

    @PostMapping("/raise-issue")
    public ResponseEntity<ChatResponse> raiseIssue(@Valid @RequestBody ChatRequest request) {
        try {
            logger.debug("Processing issue request from user: {}", request.getUsername());
            
            String prompt = String.format("Raise an issue for user: %s with issue: %s", 
                    request.getUsername(), request.getMessage());
            
            String response = chatClient.prompt(prompt)
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, request.getUsername()))
                    .call()
                    .content();
            
            logger.debug("Issue request processed successfully for user: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(new ChatResponse(response));
        } catch (Exception e) {
            logger.error("Error processing issue request for user: {}", request.getUsername(), e);
            throw new RuntimeException("Failed to process issue request", e);
        }
    }
}