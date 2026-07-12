package com.project.springAIClient.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    // Not using now, as started consuming mcp server
    @Value("classpath:systemMessageTemplate.st")
    private Resource resource;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(value = "username") String username, @RequestParam("message") String message) {
        return chatClient.prompt(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, username))
                .call().content();
    }

    @GetMapping("/raise-issue")
    public String raiseIssue(@RequestParam("username") String username, @RequestParam("issue") String issue) {
        return chatClient.prompt("Raise an issue for user: " + username + " with issue: " + issue)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, username))
                .call().content();
    }
}